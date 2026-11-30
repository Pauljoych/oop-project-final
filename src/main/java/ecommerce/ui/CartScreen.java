package ecommerce.ui;

import ecommerce.dao.CartDao;
import ecommerce.dao.CouponDao;
import ecommerce.dao.OrderDao;
import ecommerce.model.Cart;
import ecommerce.model.Coupon;
import ecommerce.model.Order;
import ecommerce.model.User;

import java.util.List;

/** Cart, price breakdown and checkout (Cash on Delivery). OWNER: Person 3. */
public class CartScreen {
    private final User user;
    private final CartDao cartDao = new CartDao();
    private final CouponDao couponDao = new CouponDao();
    private final OrderDao orderDao = new OrderDao();

    /** @param user logged-in user */
    public CartScreen(User user) { this.user = user; }

    /** Shows the cart; change quantity, remove, or checkout. */
    public void show() {
        while (true) {
            Cart cart = cartDao.findCart(user.getUserId());
            if (cart.isEmpty()) { ConsoleUI.info("Your cart is empty. Add products from \"Browse\"."); return; }
            printCart(cart);
            printBreakdown(cart, null);
            System.out.println();
            ConsoleUI.option(1, "Change quantity");
            ConsoleUI.option(2, "Remove a product");
            ConsoleUI.option(3, "Checkout");
            ConsoleUI.option(0, "Back");
            switch (InputHelper.readInt("Your choice: ", 0, 3)) {
                case 1 -> changeQuantity(cart);
                case 2 -> remove(cart);
                case 3 -> { if (checkout(cart)) { return; } }
                default -> { return; }
            }
        }
    }

    private void printCart(Cart cart) {
        String fmt = "%-4s %-30s %5s %14s %14s%n";
        System.out.println();
        System.out.print(ConsoleUI.BOLD + ConsoleUI.CYAN);
        System.out.printf(fmt, "ID", "Product", "Qty", "Unit(+VAT)", "Line total");
        System.out.print(ConsoleUI.RESET);
        for (Cart.Item i : cart.getItems()) {
            System.out.printf(fmt, i.product().getProductId(), ConsoleUI.pad(i.product().getName(), 30), i.quantity(),
                    ConsoleUI.money(i.product().getPriceWithVat()), ConsoleUI.money(Cart.lineTotal(i)));
            if (i.quantity() > i.product().getStockQuantity()) {
                ConsoleUI.error("  Only " + i.product().getStockQuantity() + " left in stock - please lower the quantity.");
            }
        }
    }

    private static void printBreakdown(Cart cart, Coupon coupon) {
        String fmt = "  %-28s %14s%n";
        System.out.println(ConsoleUI.paint(ConsoleUI.GRAY, "  " + "─".repeat(43)));
        System.out.printf(fmt, "Subtotal (excl. VAT)", ConsoleUI.money(cart.subtotal()));
        System.out.printf(fmt, "VAT", ConsoleUI.money(cart.vatTotal()));
        if (coupon != null) {
            System.out.printf(fmt, "Coupon " + coupon.getCode() + " (" + coupon.describe() + ")",
                    "-" + ConsoleUI.money(cart.discount(coupon)));
        }
        System.out.printf(fmt, "Shipping" + (cart.shipping(coupon).signum() == 0 ? " (free)" : ""),
                ConsoleUI.money(cart.shipping(coupon)));
        System.out.print(ConsoleUI.BOLD + ConsoleUI.GREEN);
        System.out.printf(fmt, "TOTAL", ConsoleUI.money(cart.total(coupon)));
        System.out.print(ConsoleUI.RESET);
        if (cart.shipping(coupon).signum() > 0) {
            ConsoleUI.info("Free shipping from " + ConsoleUI.money(Cart.FREE_SHIPPING_THRESHOLD) + ".");
        }
    }

    private Cart.Item pick(Cart cart, String prompt) {
        while (true) {
            int id = InputHelper.readInt(prompt, 0, Integer.MAX_VALUE);
            if (id == 0) { return null; }
            for (Cart.Item i : cart.getItems()) { if (i.product().getProductId() == id) { return i; } }
            ConsoleUI.error("Product #" + id + " is not in your cart.");
        }
    }

    private void changeQuantity(Cart cart) {
        Cart.Item item = pick(cart, "Product ID (0 = back): ");
        if (item == null) { return; }
        int stock = item.product().getStockQuantity();
        int qty = InputHelper.readInt("New quantity (1-" + stock + ", 0 = remove): ", 0, stock);
        if (qty == 0) {
            cartDao.remove(user.getUserId(), item.product().getProductId());
        } else {
            cartDao.setQuantity(user.getUserId(), item.product().getProductId(), qty);
        }
        ConsoleUI.success("Cart updated.");
    }

    private void remove(Cart cart) {
        Cart.Item item = pick(cart, "Product ID to remove (0 = back): ");
        if (item == null) { return; }
        cartDao.remove(user.getUserId(), item.product().getProductId());
        ConsoleUI.success("'" + item.product().getName() + "' removed.");
    }

    /** @return true if an order was placed */
    private boolean checkout(Cart cart) {
        Coupon coupon = null;
        List<Coupon> coupons = couponDao.findUnused(user.getUserId());
        if (!coupons.isEmpty()) {
            System.out.println("\nYour coupons:");
            for (int i = 0; i < coupons.size(); i++) {
                ConsoleUI.option(i + 1, coupons.get(i).getCode() + "  " + coupons.get(i).describe());
            }
            int c = InputHelper.readInt("Use a coupon (0 = no coupon): ", 0, coupons.size());
            if (c > 0) { coupon = coupons.get(c - 1); }
        }
        System.out.println();
        printBreakdown(cart, coupon);
        System.out.println("  Payment: Cash on Delivery");
        if (!InputHelper.confirm("Place the order?")) { ConsoleUI.info("Checkout cancelled."); return false; }
        Order order = orderDao.checkout(user.getUserId(), cart, coupon);
        ConsoleUI.success("Order #" + order.getOrderId() + " placed! Total " + ConsoleUI.money(order.getTotal())
                + " - pay on delivery. Status: DELIVERED.");
        ConsoleUI.info("You earned a spin on the Wheel of Fortune! 🎡");
        return true;
    }
}
