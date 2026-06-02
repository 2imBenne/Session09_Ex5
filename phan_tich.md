# Phân tích: JSON Log vs Text Log trong hệ thống Monitor (ELK/Datadog)

## 2 lý do JSON Log vượt trội hơn Text Log

### 1. Máy có thể phân tích (parse) tự động — không cần viết regex

**Text Log:**
```
2024-01-15 10:23:45 ERROR [main] OrderService - Đứt kết nối DB!
```
Để ELK/Datadog trích xuất được `timestamp`, `level`, `message` từ dòng trên, phải viết một bộ quy tắc Grok/regex phức tạp và dễ vỡ khi format thay đổi.

**JSON Log:**
```json
{
  "@timestamp": "2024-01-15T10:23:45.123Z",
  "level": "ERROR",
  "logger": "com.session09_bai5.SystemFailureMonitorAspect",
  "message": "Đứt kết nối DB!",
  "requestId": "a1b2c3d4-..."
}
```
Elasticsearch nhận JSON và **lập tức index từng trường** mà không cần bước parse trung gian. Kibana/Datadog có thể ngay lập tức vẽ biểu đồ số lỗi theo `level`, lọc theo `requestId`, hay group theo `logger` — **không cần cấu hình thêm bất kỳ điều gì**.

---

### 2. Dữ liệu ngữ cảnh (MDC) được truyền tải nguyên vẹn như một trường độc lập

**Text Log:**
Các trường tùy chỉnh như `requestId` phải nhúng vào chuỗi message:
```
ERROR - [requestId=a1b2c3d4] Đứt kết nối DB!
```
Để lọc theo `requestId` trong ELK, phải parse lại chuỗi đó bằng regex, không đảm bảo nhất quán.

**JSON Log:**
MDC tự động được LogstashEncoder ánh xạ thành các trường JSON riêng biệt:
```json
{
  "message": "Đứt kết nối DB!",
  "requestId": "a1b2c3d4-e5f6-..."
}
```
Hệ thống monitor nhận `requestId` là **một trường dữ liệu có kiểu chuẩn**, cho phép tìm kiếm chính xác (`requestId: "a1b2c3d4"`), tạo alert tự động, hay trace toàn bộ luồng của một request xuyên suốt nhiều service — đây là nền tảng của **Distributed Tracing** trong Microservices.
