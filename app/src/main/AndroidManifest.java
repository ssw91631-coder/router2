package com.router.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private String ip, user, pass;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        showLogin();
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setFitsSystemWindows(true);
        return l;
    }

    private EditText field(LinearLayout root, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setSingleLine(true);
        root.addView(e);
        return e;
    }

    private Button button(String text, View.OnClickListener c) {
        Button x = new Button(this);
        x.setText(text);
        x.setBackgroundColor(Color.rgb(13, 110, 120));
        x.setTextColor(Color.WHITE);
        x.setOnClickListener(c);
        return x;
    }

    private void showLogin() {
        web = null;
        SharedPreferences p = getPreferences(MODE_PRIVATE);
        LinearLayout root = column();
        root.setPadding(60, 160, 60, 60);
        TextView title = new TextView(this);
        title.setText("راوتري");
        title.setTextSize(32);
        root.addView(title);
        EditText eIp = field(root, "عنوان الراوتر", p.getString("ip", "192.168.1.1"));
        EditText eUser = field(root, "اسم المستخدم", p.getString("user", ""));
        EditText ePass = field(root, "كلمة السر", "");
        ePass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        root.addView(button("دخول", v -> {
            ip = eIp.getText().toString().trim();
            user = eUser.getText().toString().trim();
            pass = ePass.getText().toString();
            p.edit().putString("ip", ip).putString("user", user).apply();
            showRouter();
        }));
        setContentView(root);
    }

    private void showRouter() {
        LinearLayout root = column();
        LinearLayout bar = new LinearLayout(this);
        web = new WebView(this);
        String[] names = {"الرئيسية", "رجوع", "تحديث", "خروج"};
        View.OnClickListener[] actions = {
            v -> web.loadUrl("http://" + ip),
            v -> { if (web.canGoBack()) web.goBack(); },
            v -> web.reload(),
            v -> { web.destroy(); showLogin(); }
        };
        for (int i = 0; i < names.length; i++)
            bar.addView(button(names[i], actions[i]), new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(bar);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (ip.equals(android.net.Uri.parse(url).getHost())) fill(view);
            }
        });
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        web.loadUrl("http://" + ip);
    }

    // يملأ خانات الدخول في صفحة الراوتر، وانت تضغط زرار الدخول
    private void fill(WebView view) {
        String js = "(function(u,p){function f(d){var i=d.querySelectorAll('input'),t=null;"
            + "for(var k=0;k<i.length;k++){var x=i[k];if(x.type=='text')t=x;"
            + "if(x.type=='password'){if(t)t.value=u;x.value=p;return;}}"
            + "var r=d.querySelectorAll('frame,iframe');for(var j=0;j<r.length;j++)"
            + "try{f(r[j].contentDocument)}catch(e){}}f(document)})("
            + JSONObject.quote(user) + "," + JSONObject.quote(pass) + ")";
        view.evaluateJavascript(js, null);
        pass = "";
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
