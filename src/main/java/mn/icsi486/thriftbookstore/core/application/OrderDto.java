package mn.icsi486.thriftbookstore.core.application;

import mn.icsi486.thriftbookstore.core.domain.BookOrder;
import mn.icsi486.thriftbookstore.core.domain.OrderStatus;

import java.time.LocalDateTime;

public record OrderDto(
        Long id,
        Long bookId,
        String buyerUsername,
        String sellerUsername,
        double price,
        OrderStatus status,
        LocalDateTime createdAt
) {
    public static OrderDto from(BookOrder order) {
        return new OrderDto(
                order.getId(),
                order.getBookId(),
                order.getBuyerUsername(),
                order.getSellerUsername(),
                order.getPrice(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
