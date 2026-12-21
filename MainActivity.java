package com.ibtech.httpmodifier;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText url, headers, body;
    private Spinner method;
    private TextView result, status;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private String lastLog = "";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(9,13,25));
        getWindow().setNavigationBarColor(Color.rgb(9,13,25));
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18),dp(22),dp(18),dp(24));
        page.setBackgroundColor(Color.rgb(9,13,25));
        scroll.addView(page);
        setContentView(scroll);

        TextView brand = text("IB  /  HTTP MODIFIER X", 21, Color.WHITE, true);
        page.addView(brand);
        TextView sub = text("REQUEST LAB  •  SAFE API TESTING", 11, Color.rgb(90,205,255), true);
        page.addView(sub);
        page.addView(space(16));

        LinearLayout panel = card();
        page.addView(panel);
        panel.addView(text("REQUEST BUILDER",14,Color.rgb(125,220,255),true));
        method = new Spinner(this);
        String[] methods = {"GET","POST","PUT","PATCH","DELETE"};
        method.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, methods));
        panel.addView(method, matchWrap());
        url = edit("https://httpbin.org/get");
        panel.addView(url, matchWrap());
        panel.addView(text("HEADERS  (one per line: Key: Value)",11,Color.LTGRAY,true));
        headers = edit("Accept: application/json");
        headers.setMinLines(3);
        panel.addView(headers, matchWrap());
        panel.addView(text("BODY  (JSON / raw text)",11,Color.LTGRAY,true));
        body = edit("{\n  \"hello\": \"IB HTTP Modifier X\"\n}");
        body.setMinLines(5);
        panel.addView(body, matchWrap());

        Button send = button("SEND REQUEST");
        panel.addView(send, matchWrap());
        send.setOnClickListener(v -> sendRequest());

        page.addView(space(14));
        LinearLayout output = card();
        page.addView(output);
        status = text("RESPONSE  •  waiting",13,Color.rgb(125,220,255),true);
        output.addView(status);
        result = text("Your response will appear here.",12,Color.WHITE,false);
        result.setTypeface(Typeface.MONOSPACE);
        result.setTextIsSelectable(true);
        output.addView(result);
        Button export = button("EXPORT LAST LOG");
        output.addView(export, matchWrap());
        export.setOnClickListener(v -> exportLog());

        page.addView(space(12));
        TextView note = text("Use only with APIs you own or are authorized to test. This app sends requests created here; it does not intercept other apps' traffic.",11,Color.rgb(170,180,200),false);
        page.addView(note);
    }

    private void sendRequest() {
        final String target = url.getText().toString().trim();
        final String verb = method.getSelectedItem().toString();
        final String hdr = headers.getText().toString();
        final String payload = body.getText().toString();
        if (!(target.startsWith("https://"))) {
            status.setText("HTTPS REQUIRED");
            result.setText("Enter a valid HTTPS URL.");
            return;
        }
        status.setText("SENDING…");
        result.setText("Connecting to endpoint…");
        worker.execute(() -> {
            HttpURLConnection c = null;
            long start = System.currentTimeMillis();
            try {
                URL u = new URL(target);
                c = (HttpURLConnection)u.openConnection();
                c.setRequestMethod(verb);
                c.setConnectTimeout(12000);
                c.setReadTimeout(15000);
                c.setInstanceFollowRedirects(false);
                for (String line : hdr.split("\\n")) {
                    int p = line.indexOf(':');
                    if (p > 0) c.setRequestProperty(line.substring(0,p).trim(), line.substring(p+1).trim());
                }
                if (!verb.equals("GET") && !verb.equals("DELETE")) {
                    c.setDoOutput(true);
                    if (!payload.isEmpty()) {
                        if (hdr.toLowerCase().contains("content-type:") == false)
                            c.setRequestProperty("Content-Type","application/json; charset=utf-8");
                        try(OutputStream os = c.getOutputStream()) {
                            os.write(payload.getBytes(StandardCharsets.UTF_8));
                        }
                    }
                }
                int code = c.getResponseCode();
                InputStream stream = code >= 400 ? c.getErrorStream() : c.getInputStream();
                String response = read(stream);
                long ms = System.currentTimeMillis()-start;
                String log = "URL: "+target+"\nMETHOD: "+verb+"\nSTATUS: "+code+"\nTIME: "+ms+" ms\n\n"+response;
                lastLog = log;
                runOnUiThread(() -> {
                    status.setText("RESPONSE  •  HTTP "+code+"  •  "+ms+" ms");
                    result.setText(response.isEmpty() ? "(empty response)" : response);
                });
            } catch(Exception e) {
                String msg = e.getClass().getSimpleName()+": "+e.getMessage();
                lastLog = "URL: "+target+"\nMETHOD: "+verb+"\nERROR: "+msg;
                runOnUiThread(() -> { status.setText("REQUEST FAILED"); result.setText(msg); });
            } finally { if(c != null) c.disconnect(); }
        });
    }

    private String read(InputStream in) throws Exception {
        if(in == null) return "";
        try(BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder s = new StringBuilder(); String line;
            while((line=r.readLine())!=null) s.append(line).append('\n');
            return s.toString();
        }
    }

    private void exportLog() {
        if(lastLog.isEmpty()) { status.setText("NO LOG TO EXPORT"); return; }
        try {
            File f = new File(getExternalFilesDir(null), "ib_http_log.txt");
            try(FileOutputStream out = new FileOutputStream(f)) {
                out.write(lastLog.getBytes(StandardCharsets.UTF_8));
            }
            status.setText("SAVED: "+f.getName());
            result.setText("Exported to app storage:\n"+f.getAbsolutePath());
        } catch(Exception e) { status.setText("EXPORT FAILED"); result.setText(e.toString()); }
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(15),dp(15),dp(15),dp(15));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(27,39,61),Color.rgb(17,23,40)});
        bg.setCornerRadius(dp(22));
        bg.setStroke(dp(1),Color.rgb(70,130,170));
        l.setBackground(bg);
        return l;
    }
    private EditText edit(String value) {
        EditText e = new EditText(this); e.setText(value); e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY); e.setTextSize(13); e.setPadding(dp(12),dp(9),dp(12),dp(9));
        e.setGravity(Gravity.TOP); e.setBackgroundColor(Color.rgb(34,44,63));
        return e;
    }
    private TextView text(String s,int size,int color,boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(0,dp(5),0,dp(7)); return t;
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(0,122,255),Color.rgb(110,70,220)});
        d.setCornerRadius(dp(16)); b.setBackground(d); return b;
    }
    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1,-2);
    }
    private View space(int h) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(h))); return v; }
    private int dp(int x) { return (int)(x*getResources().getDisplayMetrics().density); }
}
