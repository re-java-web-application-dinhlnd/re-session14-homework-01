# Báo Cáo Bài Tập: Thanh toán đơn hàng (E-commerce Payment)

## Phần 1 - Phân tích logic

- **Tại sao trạng thái bị cập nhật sai:** Các thao tác truy vấn CSDL chạy độc lập, không nằm trong cùng một giao dịch (Transaction). Khi hệ thống gặp lỗi, thay đổi trạng thái đơn hàng đã được đẩy xuống CSDL nhưng việc trừ tiền ví bị ngắt quãng nên không thực hiện được.
- **Lệnh bị thiếu:** Vòng đời của transaction chưa đầy đủ, cụ thể thiếu:
  - `session.beginTransaction()`: Để bắt đầu giao dịch.
  - `tx.commit()`: Để xác nhận lưu dữ liệu khi cả 2 bước thành công.
  - `tx.rollback()`: Để hoàn tác lại trạng thái cũ khi gặp lỗi giữa chừng.

## Phần 2 - Thực thi

Đoạn code viết lại sử dụng Transaction:

```java
public void processPayment(Long orderId, Long walletId, double totalAmount) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction tx = null;
    try {
        tx = session.beginTransaction();

        // 1. Cập nhật trạng thái đơn hàng
        Order order = session.get(Order.class, orderId);
        order.setStatus("PAID");

        // Giả lập lỗi hệ thống bất ngờ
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
        System.out.println("Lỗi hệ thống: " + e.getMessage());
    } finally {
        session.close();
    }
}
```
