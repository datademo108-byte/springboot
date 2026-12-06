package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entity.Cart;
import com.example.demo.entity.User;
import com.example.demo.repository.CartRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class CartController {

    @Autowired
    CartRepository cartRepo;

    @GetMapping("/addToCart/{id}")
    public String addToCart(
            @PathVariable Long id,
            HttpSession session)
    {
        User user =
                (User) session.getAttribute("user");

        if(user == null)
        {
            return "redirect:/login";
        }

        Cart cart =
                cartRepo.findByUserIdAndProductId(
                        user.getId(),
                        id)
                        .orElse(null);

        if(cart != null)
        {
            cart.setQuantity(
                    cart.getQuantity() + 1);
        }
        else
        {
            cart = new Cart();

            cart.setUserId(
                    user.getId());

            cart.setProductId(id);

            cart.setQuantity(1);
        }

        cartRepo.save(cart);

        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String cart(
            HttpSession session,
            Model model)
    {
        User user =
                (User) session.getAttribute("user");

        if(user == null)
        {
            return "redirect:/login";
        }

        List<Cart> cartItems =
                cartRepo.findByUserId(
                        user.getId());

        double grandTotal = 0;

        for(Cart c : cartItems)
        {
            if(c.getProduct() != null)
            {
                grandTotal +=
                        c.getProduct().getPrice()
                        * c.getQuantity();
            }
        }

        model.addAttribute(
                "cartItems",
                cartItems);

        model.addAttribute(
                "grandTotal",
                grandTotal);

        return "cart";
    }

    @GetMapping("/increase/{id}")
    public String increase(
            @PathVariable Long id)
    {
        Cart cart =
                cartRepo.findById(id)
                        .orElse(null);

        if(cart != null)
        {
            cart.setQuantity(
                    cart.getQuantity() + 1);

            cartRepo.save(cart);
        }

        return "redirect:/cart";
    }

    @GetMapping("/decrease/{id}")
    public String decrease(
            @PathVariable Long id)
    {
        Cart cart =
                cartRepo.findById(id)
                        .orElse(null);

        if(cart != null &&
           cart.getQuantity() > 1)
        {
            cart.setQuantity(
                    cart.getQuantity() - 1);

            cartRepo.save(cart);
        }

        return "redirect:/cart";
    }

    @GetMapping("/removeCart/{id}")
    public String removeCart(
            @PathVariable Long id)
    {
        cartRepo.deleteById(id);

        return "redirect:/cart";
    }
}