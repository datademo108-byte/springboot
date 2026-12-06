package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Cart;
import com.example.demo.entity.Order;
import com.example.demo.entity.User;
import com.example.demo.repository.CartRepository;
import com.example.demo.repository.OrderRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class OrderController {

    @Autowired
    private CartRepository cartRepo;

    @Autowired
    private OrderRepository orderRepo;

    @PostMapping("/placeOrder")
    public String placeOrder(HttpSession session)
    {
        User user =
                (User) session.getAttribute("user");

        if(user == null)
        {
            return "redirect:/login";
        }

        var cartItems =
                cartRepo.findByUserId(
                        user.getId());

        for(Cart c : cartItems)
        {
            Order order = new Order();

            order.setUserId(
                    user.getId());

            order.setProductId(
                    c.getProductId());

            order.setQuantity(
                    c.getQuantity());

            order.setTotalPrice(
                    c.getProduct().getPrice()
                    * c.getQuantity());

            order.setStatus(
                    "Pending");

            orderRepo.save(order);
        }

        cartRepo.deleteAll(cartItems);

        return "redirect:/myOrders";
    }

    @GetMapping("/myOrders")
    public String myOrders(
            HttpSession session,
            Model model)
    {
        User user =
                (User) session.getAttribute("user");

        if(user == null)
        {
            return "redirect:/login";
        }

        model.addAttribute(
                "orders",
                orderRepo.findByUserId(
                        user.getId()));

        return "my-orders";
    }

    @GetMapping("/admin/orders")
    public String adminOrders(
            Model model)
    {
        model.addAttribute(
                "orders",
                orderRepo.findAll());

        return "admin-orders";
    }

    @GetMapping("/updateOrderStatus/{id}")
    public String updateOrderStatus(
            @PathVariable Long id)
    {
        Order order =
                orderRepo.findById(id)
                .orElse(null);

        if(order != null)
        {
            order.setStatus(
                    "Delivered");

            orderRepo.save(order);
        }

        return "redirect:/admin/orders";
    }
}