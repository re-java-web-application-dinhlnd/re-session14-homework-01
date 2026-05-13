package com.re.service;

import com.re.entity.Order;
import com.re.entity.Wallet;
import com.re.util.HibernateUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    public void processPayment(Long orderId, Long walletId, double totalAmount) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // 1. Cập nhật trạng thái đơn hàng
            Order order = session.get(Order.class, orderId);
            order.setStatus("PAID");

            // Giả lập lỗi hệ thống
            if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

            // 2. Trừ tiền trong ví khách hàng
            Wallet wallet = session.get(Wallet.class, walletId);
            wallet.setBalance(wallet.getBalance() - totalAmount);

            tx.commit();
            System.out.println("Thanh toán thành công!");

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }
            System.err.println("Lỗi hệ thống, đã hoàn tác dữ liệu: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
