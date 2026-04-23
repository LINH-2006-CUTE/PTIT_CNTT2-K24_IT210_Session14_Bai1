package spring_boot.session14_it210_bai1.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import spring_boot.session14_it210_bai1.model.entity.Order;
import spring_boot.session14_it210_bai1.model.entity.Wallet;

@Service
public class PaymentService {

    @Autowired
    private SessionFactory sessionFactory; // Spring tự động truyền vào từ HibernateConfig

    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        // Mở session từ factory đã được inject
        Session session = sessionFactory.openSession();
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            // 1. Cập nhật Order
            Order order = session.get(Order.class, orderId);
            if (order != null) {
                order.setStatus("PAID");
                session.update(order);
            }

            // 2. Cập nhật Wallet
            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet != null && wallet.getBalance() >= totalAmount) {
                wallet.setBalance(wallet.getBalance() - totalAmount);
                session.update(wallet);
            } else {
                throw new Exception("Lỗi: Ví không đủ tiền!");
            }

            // Nếu mọi thứ OK thì chốt
            transaction.commit();
            System.out.println("Thanh toán thành công!");

        } catch (Exception e) {
            // Có lỗi thì trả về trạng thái cũ cho cả 2 thằng
            if (transaction != null) transaction.rollback();
            System.err.println("Giao dịch thất bại, đã Rollback: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}