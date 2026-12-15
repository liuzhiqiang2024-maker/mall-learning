package com.example.malldemo.controller;

import com.example.malldemo.auth.AuthInterceptor;
import com.example.malldemo.dto.CreateOrderDTO;
import com.example.malldemo.dto.LoginDTO;
import com.example.malldemo.dto.LoginVO;
import com.example.malldemo.dto.PageResult;
import com.example.malldemo.entity.Orders;

import java.util.HashMap;
import java.util.Map;
import com.example.malldemo.exception.BusinessException;
import com.example.malldemo.service.AuthService;
import com.example.malldemo.service.OrderService;
import com.example.malldemo.service.ProductService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
@Controller
public class PageController {

    private static final int TOKEN_MINUTES = 30;
    private static final Map<Integer,String> STATUS_NAMES=Map.of(
            0, "异常",
            1, "待付款",
            2, "已支付",
            3, "已取消",
            4, "已完成"
    );
    @GetMapping("/orders")
    public String orders(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                         @RequestParam(defaultValue = "1") Integer pageNum,
                         Model model) {
        PageResult<Orders> page = orderService.getOrderPage(pageNum, 10, userId);
        model.addAttribute("page", page);
        model.addAttribute("statusNames", STATUS_NAMES);
        return "orders";
    }
    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("token", "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/login";
    }


    @Autowired
    private AuthService authService;
    @Autowired
    private ProductService productService;
    @Autowired
    private OrderService orderService;
    @PostMapping("/order/buy")
    public String buy(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId,
                      @RequestParam Long productId,
                      @RequestParam(defaultValue = "1") Integer quantity) {
        CreateOrderDTO dto = new CreateOrderDTO();
        dto.setProductId(productId);
        dto.setQuantity(quantity);
        orderService.createOrder(dto, userId);
        return "redirect:/products?buy=ok";
    }
    @GetMapping("/products")
    public String products(@RequestParam(required = false) String buy,
                           @RequestParam(required = false) String err,
                           Model model) {
        model.addAttribute("products", productService.listAll());
        if ("ok".equals(buy)) {
            model.addAttribute("msg", "下单成功");
        }
        if (err != null && !err.isBlank()) {
            model.addAttribute("errMsg", err);
        }
        return "products";
    }



    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpServletResponse response,
                          Model model) {
        try {
            LoginDTO dto = new LoginDTO();
            dto.setUsername(username);
            dto.setPassword(password);
            LoginVO vo = authService.login(dto);

            ResponseCookie cookie = ResponseCookie.from("token", vo.getToken())
                    .httpOnly(true)
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(Duration.ofMinutes(TOKEN_MINUTES))
                    .build();
            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            return "redirect:/";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/")
    public String home(@RequestAttribute(AuthInterceptor.ATTR_USER_ID) Long userId, Model model) {
        model.addAttribute("userId", userId);
        return "home";
    }
}
