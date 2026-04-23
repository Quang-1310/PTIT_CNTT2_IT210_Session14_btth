package ra.edu.ptit_cntt2_it210_session14_btth.service;

import jakarta.persistence.LockModeType;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.ptit_cntt2_it210_session14_btth.model.entity.Product;
import ra.edu.ptit_cntt2_it210_session14_btth.model.entity.TransactionHistory;
import ra.edu.ptit_cntt2_it210_session14_btth.model.entity.Vendor;
import ra.edu.ptit_cntt2_it210_session14_btth.model.entity.Wallet;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
    @Autowired
    private SessionFactory sessionFactory;

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }

    @Transactional(rollbackFor = Exception.class)
    public void rechargeMoney(Long walletId, Double amount) {
        if (amount <= 0) throw new RuntimeException("Số tiền nạp phải > 0");

        Wallet wallet = getSession().find(Wallet.class, walletId);
        if (wallet == null) {
            wallet = Wallet.builder().customerId(walletId).balance(amount).build();
            getSession().persist(wallet);
        } else {
            wallet.setBalance(wallet.getBalance() + amount);
            getSession().merge(wallet);
        }

        getSession().persist(TransactionHistory.builder()
                .amount(amount).description("Nạp tiền").timestamp(LocalDateTime.now())
                .wallet(wallet).build());

        System.out.println("Thành công! Số dư: " + wallet.getBalance());
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ, rollbackFor = Exception.class)
    public void transferMoney(Long fromId, Long toId, Double amount) throws Exception {
        Wallet from = getSession().find(Wallet.class, fromId, LockModeType.PESSIMISTIC_WRITE);
        Wallet to = getSession().find(Wallet.class, toId, LockModeType.PESSIMISTIC_WRITE);

        if (from == null || to == null) throw new Exception("Ví không tồn tại");
        if (from.getBalance() < amount) throw new Exception("Không đủ số dư");

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        getSession().merge(from);
        getSession().merge(to);
        System.out.println("Chuyển tiền thành công!");
    }

    @Transactional(readOnly = true)
    public void showWalletInfo(Long walletId) {
        String hql = "SELECT w FROM Wallet w LEFT JOIN FETCH w.histories WHERE w.id = :id";
        try {
            Wallet wallet = getSession().createQuery(hql, Wallet.class)
                    .setParameter("id", walletId).getSingleResult();
            System.out.println("Chủ ví: " + wallet.getOwnerName() + " | Số dư: " + wallet.getBalance());
            System.out.println("--- Lịch sử giao dịch ---");
            wallet.getHistories().forEach(h -> System.out.println("- " + h.getTimestamp() + ": " + h.getAmount()));
        } catch (Exception e) {
            System.out.println("Không tìm thấy thông tin ví.");
        }
    }


    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return getSession().createQuery("from Product", Product.class).list();
    }

    @Transactional(readOnly = true)
    public void showRevenue() {
        List<Vendor> vendors = getSession().createQuery("from Vendor", Vendor.class).list();
        vendors.forEach(v -> System.out.println("Vendor: " + v.getVendorName() + " | DT: " + v.getTotalRevenue()));
    }
}
