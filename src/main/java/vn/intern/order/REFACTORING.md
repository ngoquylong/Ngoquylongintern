# OrderProcessor Refactoring

## SRP — Single Responsibility Principle

- `OrderValidator`: kiểm tra dữ liệu đầu vào của đơn hàng.
- `OrderPricingService`: tính subtotal và tổng khối lượng.
- `PromotionService`: tính giảm giá và xác định miễn/giảm phí vận chuyển.
- `DefaultShippingFeeCalculator`: tính phí vận chuyển.
- `CardPaymentProcessor`, `MomoPaymentProcessor`,
  `CodPaymentProcessor`, `BankTransferPaymentProcessor`:
  mỗi class xử lý một phương thức thanh toán.
- `EmailNotificationSender`, `SmsNotificationSender`,
  `ZaloNotificationSender`: mỗi class gửi thông báo qua một kênh.
- `OrderProcessor`: điều phối xử lý đơn hàng, lưu đơn và gọi các thành phần trên.

## OCP — Open/Closed Principle

`OrderProcessor.process()` làm việc qua `PaymentProcessor` và
`NotificationSender`, không chứa các nhánh chi tiết cho từng phương thức
thanh toán hoặc kênh thông báo. Có thể thêm implementation mới rồi đăng ký
trong constructor mặc định.

## LSP — Liskov Substitution Principle

Các processor thanh toán kế thừa `AbstractPaymentProcessor` và có thể được
dùng qua hợp đồng `PaymentProcessor`. Mỗi implementation trả về
`PaymentResult` theo cùng quy ước: thành công có phí, transaction ID và
status; thất bại có lý do lỗi.

## ISP — Interface Segregation Principle

`ShippingFeeCalculator`, `PaymentProcessor` và `NotificationSender` là các
interface nhỏ, chỉ chứa những hành vi cần thiết cho vai trò tương ứng.

## DIP — Dependency Inversion Principle

`OrderProcessor` nhận `ShippingFeeCalculator`, `PaymentProcessor` và
`NotificationSender` qua constructor. Phần điều phối làm việc với interface;
constructor không tham số chỉ tạo cấu hình mặc định cho demo.

## Abstract class và interface

- Interface định nghĩa hợp đồng cho tính phí vận chuyển, thanh toán và gửi
  thông báo.
- `AbstractPaymentProcessor` dùng chung luồng validate rồi execute.
- `AbstractNotificationSender` dùng chung cách tạo message, còn class con
  quyết định cách gửi theo kênh.
