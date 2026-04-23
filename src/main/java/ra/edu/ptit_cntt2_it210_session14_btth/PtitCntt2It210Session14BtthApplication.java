package ra.edu.ptit_cntt2_it210_session14_btth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import ra.edu.ptit_cntt2_it210_session14_btth.service.PaymentService;

import java.util.Scanner;

@SpringBootApplication
public class PtitCntt2It210Session14BtthApplication implements CommandLineRunner {
    @Autowired
    private PaymentService paymentService;

    public static void main(String[] args) {
        SpringApplication.run(PtitCntt2It210Session14BtthApplication.class, args);
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n========= MENU =========");
            System.out.println("1. Nạp tiền ví");
            System.out.println("2. Chuyển tiền (Ví A -> B)");
            System.out.println("3. Xem lịch sử giao dịch & Ví");
            System.out.println("4. Xem danh sách sản phẩm");
            System.out.println("5. Thống kê doanh thu Vendor");
            System.out.println("0. Thoát");
            System.out.print("Mời bạn chọn: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                if (choice == 0) {
                    System.out.println("Đang thoát hệ thống...");
                    System.exit(0);
                }

                switch (choice) {
                    case 1:
                        System.out.print("Nhập ID ví: "); Long id = Long.parseLong(sc.nextLine());
                        System.out.print("Số tiền nạp: "); Double money = Double.parseDouble(sc.nextLine());
                        paymentService.rechargeMoney(id, money);
                        break;
                    case 2:
                        System.out.print("Từ ví ID: "); Long from = Long.parseLong(sc.nextLine());
                        System.out.print("Đến ví ID: "); Long to = Long.parseLong(sc.nextLine());
                        System.out.print("Số tiền: "); Double amount = Double.parseDouble(sc.nextLine());
                        paymentService.transferMoney(from, to, amount);
                        break;
                    case 3:
                        System.out.print("Nhập ID ví: "); Long viewId = Long.parseLong(sc.nextLine());
                        paymentService.showWalletInfo(viewId);
                        break;
                    case 4:
                        paymentService.getAllProducts().forEach(p ->
                                System.out.println(p.getProductId() + ". " + p.getProductName() + " [" + p.getPrice() + "] - Kho: " + p.getStock()));
                        break;
                    case 5:
                        paymentService.showRevenue();
                        break;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: Vui lòng nhập số!");
            } catch (Exception e) {
                System.out.println("Thông báo: " + e.getMessage());
            }
        }
    }

}
