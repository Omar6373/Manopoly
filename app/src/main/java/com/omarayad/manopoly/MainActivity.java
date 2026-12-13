package com.omarayad.manopoly;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.*;
import android.text.InputType;
import java.io.InputStream;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(8,9,11), PANEL=Color.rgb(20,21,24), GOLD=Color.rgb(220,181,94), MUTED=Color.rgb(157,157,160);
    private LinearLayout root; private boolean guestMode=false;
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);showSplash();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int stroke,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void base(){root=col();root.setBackgroundColor(BG);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);LinearLayout p=col();p.setPadding(dp(20),dp(18),dp(20),dp(24));sc.addView(p);root.addView(sc,new LinearLayout.LayoutParams(-1,-1));setContentView(root);root.setTag(p);}
    private LinearLayout page(){return (LinearLayout)root.getTag();}
    private void add(LinearLayout p,View v,int h){p.addView(v,new LinearLayout.LayoutParams(-1,h<0?h:dp(h)));}
    private void gap(LinearLayout p,int h){add(p,new View(this),h);}
    private TextView btn(String s,boolean primary,Runnable run){TextView t=txt(s,15,primary?Color.rgb(22,22,22):Color.WHITE,true);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackground(shape(primary?GOLD:PANEL,primary?0:Color.rgb(70,62,47),16));t.setOnClickListener(v->{v.animate().scaleX(.97f).scaleY(.97f).setDuration(80).withEndAction(()->v.animate().scaleX(1).scaleY(1).setDuration(100).start()).start();run.run();});return t;}
    private void logo(LinearLayout p,int h){try{InputStream in=getAssets().open("hm-logo.webp");android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeStream(in);in.close();ImageView iv=new ImageView(this);iv.setImageBitmap(bm);iv.setAdjustViewBounds(true);iv.setScaleType(ImageView.ScaleType.FIT_CENTER);add(p,iv,h);}catch(Exception e){add(p,txt("♛ HM",48,Color.WHITE,true),h);}}
    private void showSplash(){base();LinearLayout p=page();p.setGravity(Gravity.CENTER);gap(p,60);logo(p,220);gap(p,12);add(p,txt("HALA MANOPLY",25,Color.WHITE,true),44);add(p,txt("A SOCIAL WORLD OF GAMES",10,GOLD,true),28);gap(p,90);add(p,txt("ASHURIAN STUDIO",11,MUTED,true),30);root.startAnimation(new AlphaAnimation(.15f,1f){{setDuration(1100);}});new android.os.Handler().postDelayed(this::showWelcome,1600);}
    private void showWelcome(){base();LinearLayout p=page();gap(p,14);logo(p,220);gap(p,8);add(p,txt("عالمك... لعبتك... وأصدقاؤك",22,Color.WHITE,true),48);add(p,txt("أربع ألعاب، مجتمع واحد، وتجربة ملكية",13,MUTED,false),32);gap(p,24);
        LinearLayout hero=col();hero.setPadding(dp(18),dp(16),dp(18),dp(16));hero.setBackground(shape(Color.rgb(25,24,22),GOLD,22));add(hero,txt("مرحباً بك في HALA MANOPLY",18,GOLD,true),42);add(hero,txt("ابدأ رحلتك في عالم المنافسة والتواصل",13,Color.LTGRAY,false),34);add(p,hero,-2);gap(p,24);
        add(p,btn("تسجيل الدخول",true,this::showLogin),54);gap(p,11);add(p,btn("إنشاء حساب جديد",false,this::showRegister),54);gap(p,11);add(p,btn("الدخول كضيف  •  متابعة بدون حساب",false,()->{guestMode=true;showHome();}),54);gap(p,16);add(p,txt("يمكنك إنشاء حساب لاحقاً لحفظ تقدمك ومزامنة بياناتك",11,MUTED,false),38);gap(p,16);add(p,txt("ASHURIAN STUDIO",10,MUTED,true),24);}
    private EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setInputType(type);e.setPadding(dp(16),dp(10),dp(16),dp(10));e.setBackground(shape(PANEL,Color.rgb(57,55,49),14));return e;}
    private void showLogin(){base();LinearLayout p=page();gap(p,22);logo(p,150);add(p,txt("تسجيل الدخول",24,Color.WHITE,true),50);gap(p,14);add(p,field("البريد الإلكتروني",InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,10);add(p,field("كلمة المرور",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,16);add(p,btn("دخول",true,()->Toast.makeText(this,"ربط تسجيل الدخول الآمن بالخادم ضمن المرحلة التالية",1).show()),54);gap(p,10);add(p,btn("نسيت كلمة المرور؟",false,this::showRecovery),48);gap(p,16);add(p,btn("الدخول كضيف",false,()->{guestMode=true;showHome();}),52);gap(p,10);add(p,btn("رجوع",false,this::showWelcome),48);}
    private void showRegister(){base();LinearLayout p=page();gap(p,20);logo(p,130);add(p,txt("إنشاء حساب",24,Color.WHITE,true),50);gap(p,14);add(p,field("اسم اللاعب",InputType.TYPE_CLASS_TEXT),54);gap(p,10);add(p,field("البريد الإلكتروني",InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,10);add(p,field("كلمة المرور",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,10);add(p,field("تأكيد كلمة المرور",InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,16);add(p,btn("إنشاء الحساب",true,()->Toast.makeText(this,"يلزم ربط خدمة الحسابات الخلفية",1).show()),54);gap(p,10);add(p,btn("رجوع",false,this::showWelcome),48);}
    private void showRecovery(){base();LinearLayout p=page();gap(p,34);add(p,txt("استعادة كلمة المرور",24,Color.WHITE,true),54);gap(p,14);add(p,field("البريد الإلكتروني",InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,16);add(p,btn("إرسال رابط الاستعادة",true,()->Toast.makeText(this,"تتطلب خدمة البريد الخلفية",1).show()),54);gap(p,12);add(p,btn("رجوع",false,this::showLogin),48);}
    private LinearLayout gameTile(String mark,String name,String subtitle,int topColor,boolean featured){
        LinearLayout card=new LinearLayout(this);card.setOrientation(0);card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16),dp(12),dp(16),dp(12));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{topColor,Color.rgb(18,18,19),Color.rgb(12,12,13)});
        bg.setCornerRadius(dp(featured?24:20));bg.setStroke(dp(1),Color.rgb(105,83,48));card.setBackground(bg);
        TextView emblem=txt(mark,featured?35:26,GOLD,true);
        emblem.setBackground(shape(Color.rgb(31,29,25),Color.rgb(112,91,55),featured?24:18));
        LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp(featured?88:66),dp(featured?88:66));
        ep.setMargins(0,0,dp(14),0);card.addView(emblem,ep);
        LinearLayout info=col();info.setGravity(Gravity.CENTER_VERTICAL);
        TextView eyebrow=txt(featured?"HALA EXCLUSIVE":"PLAY MODE",9,Color.rgb(194,157,88),true);
        eyebrow.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,eyebrow,20);
        TextView title=txt(name,featured?23:18,Color.WHITE,true);title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,title,featured?34:30);
        TextView desc=txt(subtitle,11,Color.rgb(177,174,166),false);desc.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,desc,24);
        card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=txt("‹",30,GOLD,true);card.addView(arrow,new LinearLayout.LayoutParams(dp(24),dp(40)));
        card.setOnClickListener(v->{v.animate().alpha(.82f).setDuration(90).withEndAction(()->v.animate().alpha(1f).setDuration(130).start()).start();Toast.makeText(this,name+" — سيتم تفعيل اللعب الفعلي ضمن مرحلة الألعاب",0).show();});
        return card;
    }
    private void showHome(){
        base();LinearLayout p=page();p.setPadding(dp(18),dp(12),dp(18),dp(22));
        LinearLayout top=row();TextView brand=txt("HALA MANOPLY",17,GOLD,true);brand.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        top.addView(brand,new LinearLayout.LayoutParams(0,dp(48),1));
        TextView avatar=txt(guestMode?"G":"HM",12,Color.WHITE,true);avatar.setBackground(shape(Color.rgb(34,31,26),GOLD,30));top.addView(avatar,new LinearLayout.LayoutParams(dp(42),dp(42)));add(p,top,50);
        gap(p,12);
        LinearLayout balance=row();balance.setPadding(dp(14),dp(8),dp(14),dp(8));balance.setBackground(shape(Color.rgb(20,20,21),Color.rgb(56,49,37),16));
        LinearLayout goldBox=col();add(goldBox,txt("GOLD BALANCE",8,MUTED,true),18);add(goldBox,txt("◆  0",15,GOLD,true),25);
        LinearLayout jewelBox=col();add(jewelBox,txt("JEWELS",8,MUTED,true),18);add(jewelBox,txt("✦  0",15,Color.WHITE,true),25);
        balance.addView(goldBox,new LinearLayout.LayoutParams(0,dp(45),1));View divider=new View(this);divider.setBackgroundColor(Color.rgb(65,58,45));balance.addView(divider,new LinearLayout.LayoutParams(dp(1),dp(32)));balance.addView(jewelBox,new LinearLayout.LayoutParams(0,dp(45),1));add(p,balance,62);
        gap(p,22);
        LinearLayout heading=row();TextView h=txt("اختر عالمك",23,Color.WHITE,true);h.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);heading.addView(h,new LinearLayout.LayoutParams(0,dp(38),1));heading.addView(txt("04 GAMES",9,GOLD,true));add(p,heading,40);
        TextView sub=txt("ألعابك المفضلة، بتجربة اجتماعية واحدة",12,MUTED,false);sub.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(p,sub,26);gap(p,12);
        add(p,gameTile("HM","MANOPOLY","اللعبة الرئيسية  •  تنافس وامتلك",Color.rgb(83,60,28),true),124);gap(p,10);
        LinearLayout second=row();second.addView(gameTile("D","DOMINO","ذكاء وتخطيط",Color.rgb(48,48,45),false),new LinearLayout.LayoutParams(0,dp(104),1));second.addView(new View(this),new LinearLayout.LayoutParams(dp(9),1));second.addView(gameTile("♞","CHESS","استراتيجية وتركيز",Color.rgb(34,47,51),false),new LinearLayout.LayoutParams(0,dp(104),1));add(p,second,104);gap(p,10);
        add(p,gameTile("T","TABLE / TAWLA","تحديات الطاولة الكلاسيكية",Color.rgb(76,43,27),false),104);
        gap(p,22);LinearLayout shortcutsHeader=row();TextView sh=txt("عالمك الاجتماعي",18,Color.WHITE,true);sh.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);shortcutsHeader.addView(sh,new LinearLayout.LayoutParams(0,dp(32),1));add(p,shortcutsHeader,34);
        LinearLayout shortcuts=row();
        shortcuts.addView(btn("الغرف",false,()->Toast.makeText(this,"الغرف ضمن المرحلة الاجتماعية",0).show()),new LinearLayout.LayoutParams(0,dp(46),1));
        shortcuts.addView(new View(this),new LinearLayout.LayoutParams(dp(7),1));
        shortcuts.addView(btn("المهام",false,()->Toast.makeText(this,"المهام ضمن مرحلة المكافآت",0).show()),new LinearLayout.LayoutParams(0,dp(46),1));
        shortcuts.addView(new View(this),new LinearLayout.LayoutParams(dp(7),1));
        shortcuts.addView(btn("المتجر",false,()->Toast.makeText(this,"المتجر ضمن مرحلة الاقتصاد",0).show()),new LinearLayout.LayoutParams(0,dp(46),1));add(p,shortcuts,46);
        gap(p,18);add(p,txt("الرئيسية      الغرف      الأصدقاء      الرسائل      البطولات      حسابي",9,MUTED,true),42);
        if(guestMode){gap(p,6);add(p,txt("وضع الضيف • أنشئ حساباً لحفظ تقدمك",10,GOLD,false),30);}
    }
}
