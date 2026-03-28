package com.example.inventory.service;

import com.example.inventory.model.Order;
import com.example.inventory.model.OrderItem;
import com.example.inventory.model.Product;
import com.example.inventory.repository.OrderRepository;
import com.example.inventory.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository){
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order placeOrder(Order order){
        double total = 0.0;

        for(OrderItem item: order.getItems()){
            //Fetch product from db
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            //Check Stock
            if(product.getQuantity()<item.getQuantity()){
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            //Reduce the stock
            product.setQuantity(product.getQuantity() - item.getQuantity());
            productRepository.save(product);

            //set price for this item price = item*price
            item.setPrice(product.getPrice()*item.getQuantity());

            //Link back to order
            item.setOrder(order);

            total += item.getPrice();
        }

        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(total);

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
