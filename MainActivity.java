package com.ghazaiyat.alsalehin;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int green = Color.rgb(27, 115, 75);
    private final int darkGreen = Color.rgb(18, 78, 52);
    private final int gold = Color.rgb(190, 151, 65);
    private final ArrayList<String> cart = new ArrayList<>();
    private LinearLayout root, cartBox;
    private TextView cartCount;

    private static class Product {
        String name, category, emoji;
        Product(String n, String c, String e) { name=n; category=c; emoji=e; }
    }

    private final Product[] products = new Product[] {
        new Product("كابتشينو", "مشروبات ساخنة", "☕"),
        new Product("نسكافيه", "مشروبات ساخنة", "☕"),
        new Product("قهوة", "مشروبات ساخنة", "🫘"),
        new Product("متة", "مشروبات ساخنة", "🍵"),
        new Product("شاي", "مشروبات ساخنة", "🫖"),
        new Product("إندومي خضار", "مواد غذائية", "🍜"),
        new Product("بسكويت", "سكاكر وتسالي", "🍪"),
        new Product("شيبس وموالح", "سكاكر وتسالي", "🥨")
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(darkGreen);
        getWindow().setNavigationBarColor(Color.BLACK);
        buildScreen();
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        t.setPadding(4, 8, 4, 8);
        return t;
    }

    private GradientDrawableBox rounded(int color) {
        return new GradientDrawableBox(color);
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 16, 18, 24);
        root.setBackgroundColor(Color.rgb(248, 249, 246));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("غذائيات الصالحين", 27, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        title.setPadding(12, 22, 12, 22);
        title.setBackground(rounded(darkGreen).drawable);
        root.addView(title);

        TextView subtitle = text("أهلاً بكم في تطبيق طلبات غذائيات الصالحين", 16, darkGreen, true);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(4, 14, 4, 8);
        root.addView(subtitle);

        TextView delivery = text("🚚 التوصيل ضمن مدينة الصنمين فقط", 15, green, true);
        delivery.setGravity(Gravity.CENTER);
        root.addView(delivery);

        LinearLayout cartHeader = new LinearLayout(this);
        cartHeader.setGravity(Gravity.CENTER_VERTICAL);
        cartHeader.setOrientation(LinearLayout.HORIZONTAL);
        cartCount = text("🛒 السلة: 0", 18, darkGreen, true);
        cartCount.setGravity(Gravity.CENTER);
        cartHeader.addView(cartCount, new LinearLayout.LayoutParams(0, -2, 1));
        Button clear = new Button(this);
        clear.setText("إفراغ السلة");
        clear.setOnClickListener(v -> { cart.clear(); refreshCartCount(); Toast.makeText(this, "تم إفراغ السلة", Toast.LENGTH_SHORT).show(); });
        cartHeader.addView(clear);
        root.addView(cartHeader);

        TextView section = text("الأصناف المتوفرة", 21, darkGreen, true);
        section.setPadding(4, 18, 4, 8);
        root.addView(section);

        String lastCategory = "";
        for (Product p : products) {
            if (!p.category.equals(lastCategory)) {
                TextView cat = text(p.category, 17, gold, true);
                cat.setPadding(4, 14, 4, 4);
                root.addView(cat);
                lastCategory = p.category;
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(12, 8, 12, 8);
            row.setBackground(rounded(Color.WHITE).drawable);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.setMargins(0, 5, 0, 5);
            row.setLayoutParams(rp);

            TextView label = text(p.emoji + "  " + p.name + "\nالسعر يُحدّد عند الطلب", 16, Color.rgb(45, 54, 48), true);
            label.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));

            Button add = new Button(this);
            add.setText("أضف للسلة");
            add.setTextSize(12);
            add.setOnClickListener(v -> {
                cart.add(p.name);
                refreshCartCount();
                Toast.makeText(this, "أُضيف " + p.name + " إلى السلة", Toast.LENGTH_SHORT).show();
            });
            row.addView(add);
            root.addView(row);
        }

        TextView orderTitle = text("إتمام الطلب", 21, darkGreen, true);
        orderTitle.setPadding(4, 22, 4, 8);
        root.addView(orderTitle);

        cartBox = new LinearLayout(this);
        cartBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(cartBox);

        Button send = new Button(this);
        send.setText("إرسال الطلب عبر واتساب");
        send.setTextSize(16);
        send.setTextColor(Color.WHITE);
        send.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        send.setOnClickListener(v -> sendOrder());
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 12, 0, 12);
        root.addView(send, sp);

        TextView contact = text("📍 الصنمين – الحي الغربي – جانب مسجد الصالحين\n☎ 0964937404", 14, Color.DKGRAY, false);
        contact.setGravity(Gravity.CENTER);
        contact.setPadding(8, 16, 8, 8);
        root.addView(contact);

        TextView note = text("ملاحظة: هذه نسخة أولية تجريبية. الأسعار وتفاصيل المنتجات تُؤكّد عند التواصل.", 12, Color.GRAY, false);
        note.setGravity(Gravity.CENTER);
        root.addView(note);
        refreshCartCount();
    }

    private void refreshCartCount() {
        if (cartCount != null) cartCount.setText("🛒 السلة: " + cart.size());
        if (cartBox != null) {
            cartBox.removeAllViews();
            if (cart.isEmpty()) {
                cartBox.addView(text("السلة فارغة حالياً", 14, Color.GRAY, false));
            } else {
                for (String item : cart) cartBox.addView(text("• " + item, 15, Color.DKGRAY, false));
            }
        }
    }

    private void sendOrder() {
        if (cart.isEmpty()) {
            Toast.makeText(this, "أضف صنفاً واحداً على الأقل إلى السلة", Toast.LENGTH_LONG).show();
            return;
        }
        StringBuilder message = new StringBuilder("مرحباً، أريد طلب المنتجات التالية من غذائيات الصالحين:\n");
        for (String item : cart) message.append("• ").append(item).append("\n");
        message.append("\nالاسم: \nالعنوان ضمن مدينة الصنمين: \nطريقة الاستلام: توصيل / استلام من المحل");
        try {
            String url = "https://wa.me/963964937404?text=" + URLEncoder.encode(message.toString(), "UTF-8");
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "تعذّر فتح واتساب", Toast.LENGTH_LONG).show();
        }
    }

    private static class GradientDrawableBox {
        android.graphics.drawable.GradientDrawable drawable;
        GradientDrawableBox(int color) {
            drawable = new android.graphics.drawable.GradientDrawable();
            drawable.setColor(color);
            drawable.setCornerRadius(22);
            drawable.setStroke(1, Color.rgb(225, 230, 222));
        }
    }
}
