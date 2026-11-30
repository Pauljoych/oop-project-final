package ecommerce.ui;

import ecommerce.dao.CouponDao;
import ecommerce.dao.OrderDao;
import ecommerce.model.Coupon;
import ecommerce.model.Order;
import ecommerce.model.User;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Purchase history, Wheel of Fortune, coupons. OWNER: Person 3. */
public class OrderScreen {
    /** Wheel prizes: type and value. */
    private static final String[][] PRIZES = {
        {"PERCENTAGE", "5"}, {"FIXED", "50"}, {"PERCENTAGE", "10"}, {"FIXED", "100"},
        {"PERCENTAGE", "15"}, {"FIXED", "150"}, {"PERCENTAGE", "20"}
    };
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final User user;
    private final OrderDao orderDao = new OrderDao();
    private final CouponDao couponDao = new CouponDao();

    /** @param user logged-in user */
    public OrderScreen(User user) { this.user = user; }

    /** Lists all orders with their items and totals. */
    public void purchaseHistory() {
        List<Order> orders = orderDao.findByCustomer(user.getUserId());
        if (orders.isEmpty()) { ConsoleUI.info("You have not bought anything yet."); return; }
        for (Order o : orders) {
            System.out.println();
            System.out.println(ConsoleUI.paint(ConsoleUI.BOLD + ConsoleUI.CYAN, "Order #" + o.getOrderId() + "  "
                    + (o.getCreatedAt() == null ? "" : o.getCreatedAt().format(DATE)) + "  Cash on Delivery  DELIVERED"));
            for (Order.Item i : o.getItems()) {
                System.out.printf("   %3d x %-34s %14s%n", i.quantity(), ConsoleUI.pad(i.productName(), 34),
                        ConsoleUI.money(i.lineTotal()));
            }
            System.out.printf("   Subtotal %s + VAT %s - discount %s + shipping %s = %s%n",
                    ConsoleUI.money(o.getSubtotal()), ConsoleUI.money(o.getVatTotal()), ConsoleUI.money(o.getDiscount()),
                    ConsoleUI.money(o.getShippingFee()), ConsoleUI.paint(ConsoleUI.BOLD + ConsoleUI.GREEN, ConsoleUI.money(o.getTotal())));
        }
    }

    /** Every order gives one spin; a spin always wins a coupon. */
    public void spinWheel() {
        int spins = orderDao.countSpins(user.getUserId());
        if (spins == 0) { ConsoleUI.info("No spins left. Every purchase gives you one spin!"); return; }
        ConsoleUI.info("You have " + spins + " spin(s).");
        if (!InputHelper.confirm("Spin the wheel now?") || !orderDao.useSpin(user.getUserId())) { return; }

        int win = RANDOM.nextInt(PRIZES.length);
        int steps = PRIZES.length * 3 + win;                 // a few full turns, then stop on the prize
        for (int s = 0; s <= steps; s++) {
            System.out.print("\r  🎡  " + ConsoleUI.paint(ConsoleUI.BOLD + ConsoleUI.YELLOW,
                    ConsoleUI.pad(label(PRIZES[s % PRIZES.length]), 14)));
            ConsoleUI.sleep(40 + s * 8L);
        }
        System.out.println();

        Coupon coupon = Coupon.create(PRIZES[win][0]);
        coupon.setUserId(user.getUserId());
        coupon.setDiscountValue(new BigDecimal(PRIZES[win][1]));
        coupon.setCode(newCode());
        couponDao.insert(coupon);
        ConsoleUI.success("You won " + coupon.describe() + "! Coupon code: " + coupon.getCode());
    }

    /** Lists unused coupons. */
    public void showCoupons() {
        List<Coupon> coupons = couponDao.findUnused(user.getUserId());
        if (coupons.isEmpty()) { ConsoleUI.info("No coupons. Buy something and spin the wheel!"); return; }
        for (Coupon c : coupons) { System.out.println("  🎟  " + ConsoleUI.paint(ConsoleUI.BOLD, c.getCode()) + "  " + c.describe()); }
        ConsoleUI.info("Choose a coupon at checkout.");
    }

    private static String label(String[] prize) {
        return prize[0].equals("PERCENTAGE") ? "%" + prize[1] + " off" : prize[1] + " TL off";
    }

    private static String newCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder("WIN-");
        for (int i = 0; i < 8; i++) { sb.append(chars.charAt(RANDOM.nextInt(chars.length()))); }
        return sb.toString();
    }
}
