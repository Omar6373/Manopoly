package com.omarayad.manopoly;

import android.app.Activity;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.*;
import android.widget.VideoView;
import android.media.MediaPlayer;
import android.text.InputType;
import java.io.InputStream;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(8,9,11), PANEL=Color.rgb(20,21,24), GOLD=Color.rgb(220,181,94), MUTED=Color.rgb(157,157,160);
    private LinearLayout root; private boolean guestMode=false; private boolean storeOpen=false; private android.app.AlertDialog activeDialog;
    private FrameLayout activeStoreStage;
    private boolean storeTouchTracking=false;
    private int storeTouchTarget=-1;
    private boolean english=false;
    private String tr(String ar,String en){return english?en:ar;}
    private void loadLanguage(){english=getSharedPreferences("hm_settings",MODE_PRIVATE).getBoolean("english",false);}
    private void saveLanguage(boolean value){english=value;getSharedPreferences("hm_settings",MODE_PRIVATE).edit().putBoolean("english",value).apply();}
    private GradientDrawable raisedSurface(int top,int bottom,int stroke,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1),stroke);
        return d;
    }
    private void press3D(View v){
        v.animate().translationY(dp(2)).scaleX(.985f).scaleY(.985f).setDuration(75)
            .withEndAction(()->v.animate().translationY(0).scaleX(1f).scaleY(1f).setDuration(130)
            .setInterpolator(new OvershootInterpolator(1.4f)).start()).start();
    }
    private TextView raisedChoice(String label,boolean selected,Runnable action){
        TextView t=txt(label,15,selected?Color.rgb(48,34,12):Color.WHITE,true);
        t.setBackground(raisedSurface(selected?Color.rgb(255,222,137):Color.rgb(42,43,43),
            selected?Color.rgb(211,161,67):Color.rgb(18,19,20),
            selected?Color.rgb(255,239,190):Color.rgb(103,91,68),16));
        t.setElevation(dp(selected?7:4));
        t.setOnClickListener(v->{press3D(v);action.run();});
        return t;
    }
    private LinearLayout settingSwitch(String label,String subtitle,boolean initial,java.util.function.Consumer<Boolean> changed){
        LinearLayout line=row();line.setPadding(dp(10),dp(8),dp(10),dp(8));
        LinearLayout copy=col();
        TextView title=txt(label,15,Color.WHITE,true);
        title.setGravity(english?Gravity.LEFT|Gravity.CENTER_VERTICAL:Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        TextView sub=txt(subtitle,11,MUTED,false);
        sub.setGravity(english?Gravity.LEFT|Gravity.CENTER_VERTICAL:Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        add(copy,title,25);add(copy,sub,22);
        line.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        final boolean[] state={initial};
        FrameLayout track=new FrameLayout(this);
        track.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        track.setBackground(raisedSurface(initial?Color.rgb(34,190,145):Color.rgb(91,105,99),
            initial?Color.rgb(8,105,79):Color.rgb(54,65,60),
            initial?Color.rgb(145,245,213):Color.rgb(157,174,163),30));
        track.setElevation(dp(5));
        TextView knob=txt(initial?"✓":"",17,initial?Color.rgb(8,111,79):Color.rgb(85,96,89),true);
        knob.setBackground(raisedSurface(Color.rgb(255,255,248),Color.rgb(214,221,211),Color.WHITE,24));
        knob.setElevation(dp(5));
        FrameLayout.LayoutParams knobLp=new FrameLayout.LayoutParams(dp(25),dp(25),
            initial?Gravity.RIGHT|Gravity.CENTER_VERTICAL:Gravity.LEFT|Gravity.CENTER_VERTICAL);
        knobLp.setMargins(dp(2),0,dp(2),0);
        track.addView(knob,knobLp);
        LinearLayout.LayoutParams switchLp=new LinearLayout.LayoutParams(dp(54),dp(32));
        switchLp.gravity=Gravity.CENTER_VERTICAL;
        line.addView(track,switchLp);
        track.setOnClickListener(v->{
            state[0]=!state[0];
            knob.setText(state[0]?"✓":"");
            track.setBackground(raisedSurface(state[0]?Color.rgb(34,190,145):Color.rgb(91,105,99),
                state[0]?Color.rgb(8,105,79):Color.rgb(54,65,60),
                state[0]?Color.rgb(145,245,213):Color.rgb(157,174,163),30));
            FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)knob.getLayoutParams();
            lp.gravity=state[0]?Gravity.RIGHT|Gravity.CENTER_VERTICAL:Gravity.LEFT|Gravity.CENTER_VERTICAL;
            knob.setLayoutParams(lp);
            press3D(track);
            changed.accept(state[0]);
        });
        return line;
    }
    private void showSettingsDialog(){
        showSettingsDialog("privacy");
    }
    private void showSettingsDialog(String selectedTab){
        final String[] active={selectedTab};
        LinearLayout panel=col();panel.setPadding(dp(18),dp(15),dp(18),dp(15));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(28,92,75),Color.rgb(19,49,44),Color.rgb(25,35,32)});
        bg.setCornerRadius(dp(26));bg.setStroke(dp(1),Color.rgb(91,205,166));panel.setBackground(bg);
        TextView heading=txt(tr("الإعدادات  ⚙","Settings  ⚙"),23,Color.rgb(255,224,157),true);
        add(panel,heading,46);
        LinearLayout tabs=row();
        TextView privacy=raisedChoice(tr("الخصوصية","Privacy"),active[0].equals("privacy"),()->switchSettingsTab("privacy"));
        TextView account=raisedChoice(tr("الحساب","Account"),active[0].equals("account"),()->switchSettingsTab("account"));
        LinearLayout.LayoutParams tabLp=new LinearLayout.LayoutParams(0,dp(48),1);
        tabs.addView(privacy,tabLp);
        View tabGap=new View(this);tabs.addView(tabGap,new LinearLayout.LayoutParams(dp(8),1));
        TextView accountBtn=account;tabs.addView(accountBtn,new LinearLayout.LayoutParams(0,dp(48),1));
        add(panel,tabs,52);gap(panel,7);
        if(active[0].equals("privacy")){
            add(panel,settingSwitch(tr("المؤثرات الصوتية","Sound effects"),tr("تشغيل أصوات التفاعل","Play interaction sounds"),true,v->{}),58);
            add(panel,settingSwitch(tr("موسيقى اللعبة","Game music"),tr("تشغيل الموسيقى داخل اللعبة","Play in-game music"),false,v->{}),58);
            add(panel,settingSwitch(tr("الإشعارات","Notifications"),tr("تنبيهات الدعوات والأصدقاء","Invites and friends alerts"),true,v->{}),58);
        }else{
            add(panel,settingSwitch(tr("إظهار حالة الاتصال","Show online status"),tr("السماح للأصدقاء بمعرفة أنك متصل","Let friends see when you're online"),true,v->{}),58);
            add(panel,settingSwitch(tr("استقبال دعوات اللعب","Receive game invites"),tr("السماح بدعوتك إلى الغرف والمباريات","Allow invitations to rooms and matches"),true,v->{}),58);
            add(panel,settingSwitch(tr("طلبات الصداقة","Friend requests"),tr("السماح للاعبين بإرسال طلبات صداقة","Allow players to send friend requests"),true,v->{}),58);
            add(panel,settingSwitch(tr("ظهور الملف الشخصي","Profile visibility"),tr("السماح للآخرين بمشاهدة ملفك","Allow others to view your profile"),true,v->{}),58);
            add(panel,settingSwitch(tr("السماح بمشاهدة اللعب","Allow spectating"),tr("السماح للأصدقاء بمشاهدة مبارياتك","Allow friends to spectate your games"),false,v->{}),58);
        }
        TextView languageTitle=txt(tr("لغة التطبيق","App language"),15,Color.WHITE,true);
        languageTitle.setGravity(english?Gravity.LEFT|Gravity.CENTER_VERTICAL:Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        add(panel,languageTitle,34);
        LinearLayout langs=row();
        TextView ar=raisedChoice("العربية",!english,()->changeSettingsLanguage(false,active[0]));
        TextView en=raisedChoice("English",english,()->changeSettingsLanguage(true,active[0]));
        langs.addView(ar,new LinearLayout.LayoutParams(0,dp(46),1));
        langs.addView(new View(this),new LinearLayout.LayoutParams(dp(8),1));
        langs.addView(en,new LinearLayout.LayoutParams(0,dp(46),1));
        add(panel,langs,50);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(panel);
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setView(scroll).create();
        activeDialog=dialog;dialog.show();
        if(dialog.getWindow()!=null){
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels-dp(24),-2);
        }
    }
    private void switchSettingsTab(String tab){
        if(activeDialog!=null){
            android.app.AlertDialog old=activeDialog;
            activeDialog=null;
            old.setOnDismissListener(d->showSettingsDialog(tab));
            old.dismiss();
        }else showSettingsDialog(tab);
    }
    private void changeSettingsLanguage(boolean value,String tab){
        saveLanguage(value);
        if(activeDialog!=null){
            android.app.AlertDialog old=activeDialog;
            activeDialog=null;
            old.setOnDismissListener(d->{showHome();showSettingsDialog(tab);});
            old.dismiss();
        }else{showHome();showSettingsDialog(tab);}
    }
    private void breathe(View v,long delay){
        ObjectAnimator a=ObjectAnimator.ofPropertyValuesHolder(v,
            PropertyValuesHolder.ofFloat(View.SCALE_X,1f,1.018f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y,1f,1.018f),
            PropertyValuesHolder.ofFloat(View.ALPHA,.94f,1f));
        a.setDuration(2400);a.setStartDelay(delay);a.setRepeatCount(ValueAnimator.INFINITE);a.setRepeatMode(ValueAnimator.REVERSE);a.setInterpolator(new AccelerateDecelerateInterpolator());a.start();
    }
    private void reveal(View v,long delay){v.setAlpha(0f);v.setTranslationY(dp(14));v.animate().alpha(1f).translationY(0).setStartDelay(delay).setDuration(420).setInterpolator(new AccelerateDecelerateInterpolator()).start();}
    @Override public void onCreate(Bundle b){super.onCreate(b);loadLanguage();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);showSplash();}
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int stroke,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    private TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;}
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private void base(){root=col();root.setBackgroundColor(BG);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);LinearLayout p=col();p.setPadding(dp(20),dp(18),dp(20),dp(24));sc.addView(p);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);root.setTag(p);}
    private LinearLayout page(){return (LinearLayout)root.getTag();}
    private void add(LinearLayout p,View v,int h){p.addView(v,new LinearLayout.LayoutParams(-1,h<0?h:dp(h)));}
    private void gap(LinearLayout p,int h){add(p,new View(this),h);}
    private TextView btn(String s,boolean primary,Runnable run){TextView t=txt(s,15,primary?Color.rgb(22,22,22):Color.WHITE,true);t.setPadding(dp(12),dp(12),dp(12),dp(12));t.setBackground(shape(primary?GOLD:PANEL,primary?0:Color.rgb(70,62,47),16));t.setOnClickListener(v->{v.animate().scaleX(.97f).scaleY(.97f).setDuration(80).withEndAction(()->v.animate().scaleX(1).scaleY(1).setDuration(100).start()).start();run.run();});return t;}
    private void logo(LinearLayout p,int h){try{InputStream in=getAssets().open("hm-logo.webp");android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeStream(in);in.close();ImageView iv=new ImageView(this);iv.setImageBitmap(bm);iv.setAdjustViewBounds(true);iv.setScaleType(ImageView.ScaleType.FIT_CENTER);add(p,iv,h);}catch(Exception e){add(p,txt("♛ HM",48,Color.WHITE,true),h);}}
    private void showSplash(){base();LinearLayout p=page();p.setGravity(Gravity.CENTER);gap(p,60);logo(p,220);gap(p,12);add(p,txt("HALA MANOPLY",25,Color.WHITE,true),44);add(p,txt("A SOCIAL WORLD OF GAMES",10,GOLD,true),28);gap(p,90);add(p,txt("ASHURIAN STUDIO",11,MUTED,true),30);root.startAnimation(new AlphaAnimation(.15f,1f){{setDuration(1100);}});new android.os.Handler().postDelayed(this::showWelcome,1600);}
    private void showWelcome(){base();LinearLayout p=page();gap(p,14);logo(p,220);gap(p,8);add(p,txt(tr("عالمك... لعبتك... وأصدقاؤك","Your world... your game... your friends"),22,Color.WHITE,true),48);add(p,txt(tr("أربع ألعاب، مجتمع واحد، وتجربة ملكية","Four games, one community, one premium experience"),13,MUTED,false),32);gap(p,24);
        LinearLayout hero=col();hero.setPadding(dp(18),dp(16),dp(18),dp(16));hero.setBackground(shape(Color.rgb(25,24,22),GOLD,22));add(hero,txt(tr("مرحباً بك في HALA MANOPLY","Welcome to HALA MANOPLY"),18,GOLD,true),42);add(hero,txt(tr("ابدأ رحلتك في عالم المنافسة والتواصل","Start your journey of competition and connection"),13,Color.LTGRAY,false),34);add(p,hero,-2);gap(p,24);
        add(p,btn(tr("تسجيل الدخول","Log in"),true,this::showLogin),54);gap(p,11);add(p,btn(tr("إنشاء حساب جديد","Create a new account"),false,this::showRegister),54);gap(p,11);add(p,btn(tr("الدخول كضيف  •  متابعة بدون حساب","Continue as guest • No account needed"),false,()->{guestMode=true;showHome();}),54);gap(p,16);add(p,txt(tr("يمكنك إنشاء حساب لاحقاً لحفظ تقدمك ومزامنة بياناتك","Create an account later to save and sync your progress"),11,MUTED,false),38);gap(p,16);add(p,txt("ASHURIAN STUDIO",10,MUTED,true),24);}
    private EditText field(String hint,int type){EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setInputType(type);e.setPadding(dp(16),dp(10),dp(16),dp(10));e.setBackground(shape(PANEL,Color.rgb(57,55,49),14));return e;}
    private void showLogin(){base();LinearLayout p=page();gap(p,22);logo(p,150);add(p,txt(tr("تسجيل الدخول","Log in"),24,Color.WHITE,true),50);gap(p,14);add(p,field(tr("البريد الإلكتروني","Email address"),InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,10);add(p,field(tr("كلمة المرور","Password"),InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,16);add(p,btn(tr("دخول","Log in"),true,()->Toast.makeText(this,"ربط تسجيل الدخول الآمن بالخادم ضمن المرحلة التالية",1).show()),54);gap(p,10);add(p,btn(tr("نسيت كلمة المرور؟","Forgot password?"),false,this::showRecovery),48);gap(p,16);add(p,btn(tr("الدخول كضيف","Continue as guest"),false,()->{guestMode=true;showHome();}),52);gap(p,10);add(p,btn(tr("رجوع","Back"),false,this::showWelcome),48);}
    private void showRegister(){base();LinearLayout p=page();gap(p,20);logo(p,130);add(p,txt(tr("إنشاء حساب","Create account"),24,Color.WHITE,true),50);gap(p,14);add(p,field(tr("اسم اللاعب","Player name"),InputType.TYPE_CLASS_TEXT),54);gap(p,10);add(p,field(tr("البريد الإلكتروني","Email address"),InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,10);add(p,field(tr("كلمة المرور","Password"),InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,10);add(p,field(tr("تأكيد كلمة المرور","Confirm password"),InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD),54);gap(p,16);add(p,btn("إنشاء الحساب",true,()->Toast.makeText(this,"يلزم ربط خدمة الحسابات الخلفية",1).show()),54);gap(p,10);add(p,btn(tr("رجوع","Back"),false,this::showWelcome),48);}
    private void showRecovery(){base();LinearLayout p=page();gap(p,34);add(p,txt(tr("استعادة كلمة المرور","Password recovery"),24,Color.WHITE,true),54);gap(p,14);add(p,field(tr("البريد الإلكتروني","Email address"),InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),54);gap(p,16);add(p,btn(tr("إرسال رابط الاستعادة","Send recovery link"),true,()->Toast.makeText(this,"تتطلب خدمة البريد الخلفية",1).show()),54);gap(p,12);add(p,btn(tr("رجوع","Back"),false,this::showLogin),48);}
    private LinearLayout gameTile(String mark,String name,String subtitle,int topColor,boolean featured){
        LinearLayout card=new LinearLayout(this);card.setOrientation(0);card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16),dp(12),dp(16),dp(12));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{topColor,Color.rgb(18,18,19),Color.rgb(12,12,13)});
        bg.setCornerRadius(dp(featured?24:20));bg.setStroke(dp(1),Color.rgb(170,132,67));card.setBackground(bg);card.setElevation(dp(9));
        TextView emblem=txt(mark,featured?35:26,GOLD,true);
        emblem.setBackground(shape(Color.rgb(31,29,25),Color.rgb(172,135,72),featured?24:18));emblem.setElevation(dp(5));
        LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp(featured?88:66),dp(featured?88:66));
        ep.setMargins(0,0,dp(14),0);card.addView(emblem,ep);
        LinearLayout info=col();info.setGravity(Gravity.CENTER_VERTICAL);
        TextView eyebrow=txt(featured?"HALA EXCLUSIVE":"PLAY MODE",9,Color.rgb(194,157,88),true);
        eyebrow.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,eyebrow,20);
        TextView title=txt(name,featured?23:18,Color.WHITE,true);title.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,title,featured?34:30);
        TextView desc=txt(subtitle,11,Color.rgb(177,174,166),false);desc.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);add(info,desc,24);
        card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView arrow=txt("‹",30,GOLD,true);card.addView(arrow,new LinearLayout.LayoutParams(dp(24),dp(40)));
        reveal(card,0);
        card.setOnClickListener(v->{v.animate().alpha(.82f).setDuration(90).withEndAction(()->v.animate().alpha(1f).setDuration(130).start()).start();Toast.makeText(this,name+" — سيتم تفعيل اللعب الفعلي ضمن مرحلة الألعاب",0).show();});
        return card;
    }
    private TextView smallAction(String label,Runnable action){
        TextView t=txt(label,11,Color.WHITE,true);t.setBackground(shape(Color.rgb(28,29,29),Color.rgb(82,68,43),14));
        t.setOnClickListener(v->{v.animate().alpha(.65f).setDuration(90).withEndAction(()->v.animate().alpha(1f).setDuration(120).start()).start();action.run();});
        return t;
    }
    private LinearLayout sectionTitle(String title,String action,Runnable run){
        LinearLayout r=row();TextView t=txt(title,19,Color.WHITE,true);t.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);
        r.addView(t,new LinearLayout.LayoutParams(0,dp(36),1));
        if(action!=null)r.addView(smallAction(action,run),new LinearLayout.LayoutParams(-2,dp(32)));
        return r;
    }
    private void addBottomNavigation(int selected){
        LinearLayout nav=row();
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(dp(8),dp(12),dp(8),dp(9));
        GradientDrawable navBg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.argb(178,31,32,34),Color.argb(188,9,10,12)});
        navBg.setCornerRadius(dp(25));
        navBg.setStroke(dp(1),Color.argb(175,160,163,170));
        nav.setBackground(navBg);
        nav.setElevation(dp(10));

        // Four destinations: the home tab is the games hub.
        String[] labels=english?new String[]{"Profile","Messages","Rooms","Home"}:new String[]{tr("حسابي","Profile"),tr("الرسائل","Messages"),tr("الغرف","Rooms"),tr("الرئيسية","Home")};
        for(int i=0;i<labels.length;i++){
            final int idx=i;
            boolean active=i==selected;
            LinearLayout item=col();
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(1),dp(2),dp(1),dp(1));

            FrameLayout iconFrame=new FrameLayout(this);
            iconFrame.setClipChildren(false);
            iconFrame.setClipToPadding(false);
            if(active){
                GradientDrawable activeBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[]{Color.rgb(91,94,101),Color.rgb(43,45,50)});
                activeBg.setShape(GradientDrawable.OVAL);
                activeBg.setStroke(dp(1.5f),Color.rgb(205,208,215));
                iconFrame.setBackground(activeBg);
                iconFrame.setElevation(dp(8));
            }
            NavIconView icon=new NavIconView(i,active);
            FrameLayout.LayoutParams iconLp=new FrameLayout.LayoutParams(dp(25),dp(25),Gravity.CENTER);
            iconFrame.addView(icon,iconLp);
            LinearLayout.LayoutParams frameLp=new LinearLayout.LayoutParams(dp(active?48:42),dp(active?48:42));
            item.addView(iconFrame,frameLp);
            if(active){
                iconFrame.setScaleX(.68f);iconFrame.setScaleY(.68f);iconFrame.setRotation(-16f);iconFrame.setAlpha(.45f);
                iconFrame.animate().scaleX(1f).scaleY(1f).rotation(0f).alpha(1f)
                    .setStartDelay(25).setDuration(520).setInterpolator(new OvershootInterpolator(1.7f)).start();
            }

            TextView label=txt(labels[i],10,active?Color.rgb(232,234,239):Color.rgb(157,160,167),active);
            LinearLayout.LayoutParams labelLp=new LinearLayout.LayoutParams(-1,dp(20));
            labelLp.topMargin=dp(4);
            item.addView(label,labelLp);
            if(active){label.setAlpha(0f);label.setTranslationY(dp(5));label.animate().alpha(1f).translationY(0).setStartDelay(90).setDuration(260).start();}
            if(active){
                View indicator=new View(this);
                indicator.setBackground(shape(Color.rgb(202,207,216),0,8));
                LinearLayout.LayoutParams indicatorLp=new LinearLayout.LayoutParams(dp(20),dp(2));
                indicatorLp.topMargin=dp(1);
                item.addView(indicator,indicatorLp);
            }
            item.setOnClickListener(v->{
                v.animate().scaleX(.94f).scaleY(.94f).setDuration(90)
                    .withEndAction(()->v.animate().scaleX(1f).scaleY(1f).setDuration(160).start()).start();
                openNavigation(idx);
            });
            nav.addView(item,new LinearLayout.LayoutParams(0,dp(75),1));
        }
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(97)));
        root.setPadding(dp(9),0,dp(9),dp(7));
    }

    // Clean vector line icons based on the SVG icon set added to the repository.
    private class NavIconView extends View {
        private final int kind;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int color;
        NavIconView(int kind,boolean active){
            super(MainActivity.this);
            this.kind=kind;
            color=active?Color.rgb(242,244,248):Color.rgb(166,170,179);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float unit=Math.min(getWidth(),getHeight())/24f;
            canvas.save();
            canvas.translate((getWidth()-24*unit)/2f,(getHeight()-24*unit)/2f);
            canvas.scale(unit,unit);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.8f);

            Path p=new Path();
            switch(kind){
                case 0: // Profile
                    canvas.drawCircle(12,7.2f,3.6f,paint);
                    p.moveTo(4,20);
                    p.cubicTo(4,16.1f,7.2f,14,12,14);
                    p.cubicTo(16.8f,14,20,16.1f,20,20);
                    canvas.drawPath(p,paint);
                    break;
                case 1: // Messages — matching repository chat SVG
                    p.moveTo(4,5);p.lineTo(20,5);p.lineTo(20,17);
                    p.lineTo(8,17);p.lineTo(4,20);p.close();
                    canvas.drawPath(p,paint);
                    canvas.drawLine(8,9,16,9,paint);
                    canvas.drawLine(8,13,13,13,paint);
                    break;
                case 2: // Rooms / community — matching repository people SVG
                    p.moveTo(16,20);p.lineTo(16,18.5f);
                    p.cubicTo(16,16,14.2f,14.5f,12,14.5f);
                    p.lineTo(6,14.5f);
                    p.cubicTo(3.8f,14.5f,2,16,2,18.5f);
                    p.lineTo(2,20);
                    canvas.drawPath(p,paint);
                    canvas.drawCircle(9,7.5f,4,paint);
                    p.reset();p.moveTo(17,5);
                    p.cubicTo(20,5.3f,21.2f,8.8f,19.1f,11.1f);
                    p.moveTo(18.2f,15.2f);
                    p.cubicTo(20.5f,15.7f,22,17.1f,22,20);
                    canvas.drawPath(p,paint);
                    break;
                default: // Home — matching repository home SVG
                    p.moveTo(3,10);p.lineTo(12,3);p.lineTo(21,10);
                    p.lineTo(21,20);p.lineTo(3,20);p.close();
                    canvas.drawPath(p,paint);
                    p.reset();p.moveTo(9,20);p.lineTo(9,14);p.lineTo(15,14);p.lineTo(15,20);
                    canvas.drawPath(p,paint);
                    break;
            }
            canvas.restore();
        }
    }
    private void openNavigation(int index){
        if(index==3){showHome();return;}
        String[] titles={tr("حسابي","Profile"),tr("الرسائل","Messages"),tr("الغرف","Rooms")};
        String[] descriptions={tr("ملفك الشخصي وإعدادات الحساب","Your profile and account settings"),tr("المحادثات الخاصة ورسائل الأصدقاء","Private chats and friends’ messages"),tr("الغرف العامة والخاصة والغرف المقترحة","Public, private, and recommended rooms")};
        base();LinearLayout p=page();gap(p,24);
        add(p,txt("HALA MANOPLY",13,GOLD,true),28);gap(p,20);
        add(p,txt(titles[index],27,Color.WHITE,true),52);
        add(p,txt(descriptions[index],13,MUTED,false),42);gap(p,20);
        LinearLayout panel=col();panel.setPadding(dp(18),dp(18),dp(18),dp(18));panel.setBackground(shape(Color.rgb(28,25,20),Color.rgb(111,83,43),20));
        add(panel,txt(index==0?tr("ملفك الشخصي","Your profile"):index==1?tr("رسائلك ومحادثاتك","Your messages and conversations"):tr("الغرف المتاحة","Available rooms"),18,GOLD,true),42);
        add(panel,txt(tr("هذه الواجهة مرتبطة الآن بخيارها الصحيح من الشريط السفلي.","This page is connected to its correct bottom navigation item."),12,Color.LTGRAY,false),72);
        add(p,panel,-2);gap(p,18);add(p,btn(tr("العودة إلى مركز الألعاب","Back to Game Center"),true,this::showHome),52);
        addBottomNavigation(index);
        animateScreenIn();
    }
    private void showGames(){
        base();LinearLayout p=page();p.setPadding(dp(12),dp(12),dp(12),dp(14));
        add(p,txt("HALA MANOPLY",12,GOLD,true),26);gap(p,12);
        add(p,txt(tr("مركز الألعاب","Game Center"),25,Color.WHITE,true),48);
        add(p,txt(tr("اختَر اللعبة التي تريد الدخول إليها","Choose a game to play"),12,MUTED,false),30);gap(p,12);
        LinearLayout r1=row();
        r1.addView(lobbyTile("Screenshot_20261214-220851~4.jpg","MANOPOLY",tr("مانوبولي","Manopoly"),Color.rgb(218,153,37),()->Toast.makeText(this,tr("مانوبولي — واجهة اللعبة قيد التطوير","Manopoly game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        r1.addView(new View(this),new LinearLayout.LayoutParams(dp(10),1));
        r1.addView(lobbyTile("Screenshot_20261214-220851~5.jpg","DOMINO",tr("دومينو","Domino"),Color.rgb(23,151,197),()->Toast.makeText(this,tr("الدومينو — واجهة اللعبة قيد التطوير","Domino game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        add(p,r1,184);gap(p,10);
        LinearLayout r2=row();
        r2.addView(lobbyTile("Screenshot_20261214-220851~3.jpg","TABLE",tr("الطاولة","Table"),Color.rgb(36,151,76),()->Toast.makeText(this,tr("الطاولة — واجهة اللعبة قيد التطوير","Table game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        r2.addView(new View(this),new LinearLayout.LayoutParams(dp(10),1));
        r2.addView(lobbyTile("Screenshot_20261214-220851~2.jpg","CHESS",tr("الشطرنج","Chess"),Color.rgb(139,82,177),()->Toast.makeText(this,tr("الشطرنج — واجهة اللعبة قيد التطوير","Chess game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        add(p,r2,184);gap(p,12);
        add(p,txt(tr("أربع ألعاب — منصة واحدة","Four games — one platform"),11,MUTED,false),24);
        addBottomNavigation(3);
        animateScreenIn();
    }
    private android.graphics.Bitmap assetBitmap(String file){
        try{InputStream in=getAssets().open(file);android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeStream(in);in.close();return bm;}catch(Exception e){return null;}
    }
    private LinearLayout lobbyTile(String asset,String title,String sub,int color,Runnable action){
        LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(8),dp(8),dp(8),dp(10));
        int darker=blend(color,0.60f);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.argb(174,Color.red(color),Color.green(color),Color.blue(color)),
                Color.argb(188,Color.red(darker),Color.green(darker),Color.blue(darker))});
        bg.setCornerRadius(dp(24));bg.setStroke(dp(1),Color.argb(175,255,255,255));tile.setBackground(bg);tile.setElevation(dp(4));
        ImageView art=new ImageView(this);art.setImageBitmap(assetBitmap(asset));art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        art.setBackground(shape(Color.WHITE,Color.rgb(245,239,222),17));art.setClipToOutline(true);art.setElevation(dp(3));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(104));tile.addView(art,ap);
        // Gentle independent artwork float; card frame and labels remain still.
        ObjectAnimator floatArt=ObjectAnimator.ofFloat(art,View.TRANSLATION_Y,0f,-dp(3),0f);
        floatArt.setDuration(2800);floatArt.setRepeatCount(ValueAnimator.INFINITE);floatArt.setRepeatMode(ValueAnimator.RESTART);floatArt.setInterpolator(new AccelerateDecelerateInterpolator());floatArt.start();
        gap(tile,8);TextView name=txt(title,18,Color.WHITE,true);name.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);add(tile,name,28);
        TextView desc=txt(sub,12,Color.argb(245,255,255,255),false);desc.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);add(tile,desc,22);
        reveal(tile,80);tile.setOnClickListener(v->{v.animate().alpha(.88f).setDuration(90).withEndAction(()->v.animate().alpha(1f).setDuration(120).start()).start();action.run();});
        return tile;
    }
    private int blend(int c,float f){return Color.rgb((int)(Color.red(c)*f),(int)(Color.green(c)*f),(int)(Color.blue(c)*f));}
    private LinearLayout walletPill(String amount,boolean diamonds){
        LinearLayout pill=row();pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(5),0,dp(7),0);
        pill.setBackground(shape(Color.argb(190,23,25,29),Color.argb(185,86,78,62),12));
        TextView plus=txt("+",16,Color.rgb(18,19,21),true);
        plus.setBackground(shape(diamonds?Color.rgb(93,174,235):GOLD,0,20));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(23),dp(23));
        pp.setMargins(0,0,dp(4),0);pill.addView(plus,pp);
        plus.setOnClickListener(v->showWalletShop());
        TextView value=txt(amount,11,Color.WHITE,true);
        pill.addView(value,new LinearLayout.LayoutParams(0,dp(28),1));
        ImageView symbol=new ImageView(this);
        symbol.setImageBitmap(assetBitmap(diamonds?"wallet_diamond.webp":"wallet_gold.webp"));
        symbol.setScaleType(ImageView.ScaleType.FIT_CENTER);
        pill.addView(symbol,new LinearLayout.LayoutParams(dp(25),dp(28)));
        return pill;
    }
    private void showWalletShop(){
        base();LinearLayout p=page();gap(p,28);
        add(p,txt(tr(tr("المتجر","Store"),"Store"),25,Color.WHITE,true),48);
        add(p,txt(tr(tr("شراء الذهب والماس","Buy gold and diamonds"),"Buy gold and diamonds"),13,MUTED,false),30);gap(p,18);
        LinearLayout d=col();d.setPadding(dp(16),dp(14),dp(16),dp(14));d.setBackground(shape(Color.rgb(20,29,38),Color.rgb(65,135,190),18));
        add(d,txt(tr("◆  الماس","◆  Diamonds"),19,Color.rgb(105,190,250),true),38);
        add(d,txt(tr("رصيد الاختبار الحالي: 0","Current test balance: 0"),12,Color.WHITE,false),30);
        add(d,txt(tr("باقات شراء الماس ستُربط ببوابة الدفع لاحقاً.","Diamond packages will be connected to payment later."),11,MUTED,false),34);add(p,d,-2);gap(p,14);
        LinearLayout g=col();g.setPadding(dp(16),dp(14),dp(16),dp(14));g.setBackground(shape(Color.rgb(35,30,20),Color.rgb(145,111,52),18));
        add(g,txt(tr("●  الذهب","●  Gold"),19,GOLD,true),38);
        add(g,txt(tr("رصيد الاختبار الحالي: 4,300","Current test balance: 4,300"),12,Color.WHITE,false),30);
        add(g,txt(tr("باقات شراء الذهب ستُربط ببوابة الدفع لاحقاً.","Gold packages will be connected to payment later."),11,MUTED,false),34);add(p,g,-2);gap(p,20);
        add(p,btn(tr("رجوع إلى الرئيسية","Back to Home"),true,this::showHome),52);
        animateScreenIn();
    }

    // Force the intro video to occupy the complete immersive display.
    private class FullscreenVideoView extends VideoView {
        FullscreenVideoView(Activity context) { super(context); }
        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec));
        }
    }

    // Store intro: play the supplied clip once, then reveal the actual store screen.
    // The companion still image is bundled as a hidden resource and is never displayed separately.
    private File copyStoreAssetToCache(String assetName) throws Exception {
        File target = new File(getCacheDir(), assetName);
        try (InputStream in = getAssets().open(assetName);
             FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            out.flush();
        }
        return target;
    }

    private void openStoreWithIntro() {
        storeOpen = true;
        storeSelectedCategory = 0;
        showStore();
    }

    private void playStoreVideo(FrameLayout stage) {
        stage.setBackgroundColor(Color.BLACK);
        FullscreenVideoView video = new FullscreenVideoView(this);
        stage.addView(video, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));
        try {
            File clip = copyStoreAssetToCache("store-intro.mp4");
            video.setOnPreparedListener(player -> {
                try {
                    player.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
                } catch (Exception ignored) { }
                player.setLooping(true);
                video.start();
                activeStoreStage = stage;
            });
            video.setOnCompletionListener(player -> {
                // Defensive fallback for devices that ignore MediaPlayer looping.
                video.seekTo(0);
                video.start();
            });
            video.setOnErrorListener((player, what, extra) -> {
                Toast.makeText(this, "تعذر تشغيل فيديو المتجر", Toast.LENGTH_LONG).show();
                return true;
            });
            video.setVideoPath(clip.getAbsolutePath());
        } catch (Exception error) {
            Toast.makeText(this, "تعذر تحميل فيديو المتجر", Toast.LENGTH_LONG).show();
        }
    }

    private void addStoreVideoHotspots(FrameLayout stage, int videoWidth, int videoHeight) {
        // Coordinates are measured against the original portrait video frame.
        // The helper maps them through the same center-crop transform as the video.
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.035f,0.025f,0.175f,0.095f,()->{
            storeOpen=false; storeSelectedCategory=0; showHome();
        });
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.825f,0.025f,0.965f,0.095f,()->{
            storeOpen=false; storeSelectedCategory=0; showHome();
        });

        // First row, ordered exactly as the artwork: left chess, center dice, right room backgrounds.
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.035f,0.165f,0.345f,0.350f,()->openStoreCategory(3));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.350f,0.165f,0.650f,0.350f,()->openStoreCategory(2));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.655f,0.165f,0.965f,0.350f,()->openStoreCategory(1));

        // Second row: profile frames, domino pieces, board pieces.
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.035f,0.360f,0.345f,0.550f,()->openStoreCategory(6));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.350f,0.360f,0.650f,0.550f,()->openStoreCategory(5));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.655f,0.360f,0.965f,0.550f,()->openStoreCategory(4));

        // Third row: room entry effects, unique ID, profile backgrounds.
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.035f,0.560f,0.345f,0.755f,()->openStoreCategory(9));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.350f,0.560f,0.650f,0.755f,()->openStoreCategory(8));
        addStoreVideoHotspot(stage,videoWidth,videoHeight,0.655f,0.560f,0.965f,0.755f,()->openStoreCategory(7));
    }

    private void addStoreVideoHotspot(FrameLayout stage,int videoWidth,int videoHeight,
            float sourceLeft,float sourceTop,float sourceRight,float sourceBottom,Runnable action) {
        View hit=new View(this);
        hit.setBackgroundColor(Color.TRANSPARENT);
        hit.setClickable(true);
        hit.setFocusable(true);
        hit.setOnClickListener(v->action.run());
        stage.post(()->{
            int viewWidth=stage.getWidth(), viewHeight=stage.getHeight();
            if(viewWidth<=0||viewHeight<=0||videoWidth<=0||videoHeight<=0)return;
            float scale=Math.max(viewWidth/(float)videoWidth,viewHeight/(float)videoHeight);
            float offsetX=(viewWidth-videoWidth*scale)/2f;
            float offsetY=(viewHeight-videoHeight*scale)/2f;
            int left=Math.max(0,Math.round(offsetX+sourceLeft*videoWidth*scale));
            int top=Math.max(0,Math.round(offsetY+sourceTop*videoHeight*scale));
            int right=Math.min(viewWidth,Math.round(offsetX+sourceRight*videoWidth*scale));
            int bottom=Math.min(viewHeight,Math.round(offsetY+sourceBottom*videoHeight*scale));
            if(right<=left||bottom<=top)return;
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(right-left,bottom-top);
            lp.leftMargin=left; lp.topMargin=top;
            stage.addView(hit,lp);
        });
    }

    // Store image with fully transparent touch zones. The artwork itself remains untouched.
    private int storeSelectedCategory=0;
    private final String[] storeCategories={"خلفيات الغرفة","أغلفة النرد","قطع الشطرنج","قطع مانوبولي والطاولة","قطع الدومينو","إطارات الملف الشخصي","خلفيات الملف الشخصي","المعرف الفريد (ID)","مؤثرات الدخول للغرف"};

    private void setStoreImmersive(){
        int flags=View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        getWindow().getDecorView().setSystemUiVisibility(flags);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController controller=getWindow().getInsetsController();
            if(controller!=null){
                controller.hide(android.view.WindowInsets.Type.statusBars() |
                    android.view.WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(
                    android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }
    }

    @Override public void onWindowFocusChanged(boolean hasFocus){
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus && storeOpen)setStoreImmersive();
    }

    private void addStoreHotspot(FrameLayout stage,float left,float top,float right,float bottom,Runnable action){
        View hit=new View(this);
        hit.setBackgroundColor(Color.TRANSPARENT);
        hit.setClickable(true);
        hit.setFocusable(true);
        hit.setOnClickListener(v->action.run());
        stage.post(()->{
            if(stage.getWidth()<=0||stage.getHeight()<=0)return;
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(
                Math.max(1,(int)(stage.getWidth()*(right-left))),
                Math.max(1,(int)(stage.getHeight()*(bottom-top)))
            );
            lp.leftMargin=(int)(stage.getWidth()*left);
            lp.topMargin=(int)(stage.getHeight()*top);
            stage.addView(hit,lp);
        });
    }

    private void showStore(){
        setStoreImmersive();
        if(storeSelectedCategory==0){
            FrameLayout stage=new FrameLayout(this);
            activeStoreStage = stage;
            setContentView(stage);
            setStoreImmersive();
            playStoreVideo(stage);
            return;
        }

        base();
        LinearLayout p=page();
        p.setPadding(dp(13),dp(10),dp(13),dp(18));
        p.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(19,10,6),Color.rgb(5,5,6),Color.rgb(13,7,5)}
        ));
        LinearLayout header=row();
        TextView back=storeIconButton("‹");
        header.addView(back,new LinearLayout.LayoutParams(dp(46),dp(46)));
        back.setOnClickListener(v->{storeSelectedCategory=0;showStore();});
        LinearLayout brand=col();brand.setGravity(Gravity.CENTER);
        add(brand,txt(tr("المتجر","STORE"),25,Color.rgb(255,239,218),true),34);
        add(brand,txt("♛  HALA MANOPLY  ♛",11,Color.rgb(239,173,83),true),22);
        header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView home=storeIconButton("⌂");
        header.addView(home,new LinearLayout.LayoutParams(dp(46),dp(46)));
        home.setOnClickListener(v->{storeSelectedCategory=0;showHome();});
        add(p,header,52);gap(p,18);

        int category=storeSelectedCategory-1;
        LinearLayout titlePanel=col();titlePanel.setGravity(Gravity.CENTER);
        titlePanel.setPadding(dp(18),dp(25),dp(18),dp(25));
        titlePanel.setBackground(raisedSurface(Color.rgb(40,25,15),Color.rgb(12,9,8),Color.rgb(157,91,39),20));
        add(titlePanel,txt("✦",42,Color.rgb(255,184,91),true),65);
        add(titlePanel,txt(storeCategories[category],20,Color.WHITE,true),48);
        add(titlePanel,txt(tr("سيتم عرض المقتنيات المتاحة لهذه الفئة هنا","Available items in this category will appear here"),12,MUTED,false),42);
        add(p,titlePanel,-2);
        animateScreenIn();
    }

    private void openStoreCategory(int category){
        storeSelectedCategory=category;
        showStore();
    }

    private TextView storeIconButton(String symbol){
        TextView t=txt(symbol,29,Color.rgb(255,190,102),true);
        t.setBackground(raisedSurface(Color.rgb(49,25,12),Color.rgb(12,8,6),Color.rgb(214,126,49),13));
        t.setElevation(dp(5));return t;
    }
    private class StoreGoldArt extends View{
        private final Paint q=new Paint(Paint.ANTI_ALIAS_FLAG);private final int type;
        StoreGoldArt(Activity a,int type){super(a);this.type=type;}
        private void color(int c){q.setColor(c);q.setStyle(Paint.Style.FILL);q.setShader(null);}
        private void oval(Canvas c,float l,float t,float r,float b,int v){color(v);c.drawOval(new android.graphics.RectF(l,t,r,b),q);}
        private void box(Canvas c,float l,float t,float r,float b,float rad,int v){color(v);c.drawRoundRect(new android.graphics.RectF(l,t,r,b),rad,rad,q);}
        private void gradient(Canvas c,float l,float t,float r,float b,float rad,int x,int y){q.setShader(new android.graphics.LinearGradient(l,t,r,b,x,y,android.graphics.Shader.TileMode.CLAMP));q.setStyle(Paint.Style.FILL);c.drawRoundRect(new android.graphics.RectF(l,t,r,b),rad,rad,q);q.setShader(null);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();c.save();c.scale(w/100f,h/100f);
            int gold=Color.rgb(255,191,91),light=Color.rgb(255,231,176),bronze=Color.rgb(132,62,20),black=Color.rgb(22,14,10);
            oval(c,16,79,84,91,Color.rgb(75,37,15));gradient(c,20,73,80,84,8,gold,bronze);
            switch(type){
                case 0: case 6:
                    gradient(c,23,15,77,76,8,Color.rgb(255,203,113),bronze);
                    box(c,29,23,71,69,5,black);oval(c,36,31,64,65,Color.rgb(101,47,19));
                    for(int i=0;i<3;i++){box(c,34+i*8,36+i*2,39+i*8,59+i*2,3,gold);}break;
                case 1:
                    android.graphics.Path dice=new android.graphics.Path();dice.moveTo(50,9);dice.lineTo(83,27);dice.lineTo(50,46);dice.lineTo(17,27);dice.close();
                    gradient(c,17,9,83,46,3,light,gold);q.setShader(null);color(gold);c.drawPath(dice,q);
                    android.graphics.Path side=new android.graphics.Path();side.moveTo(17,27);side.lineTo(50,46);side.lineTo(50,82);side.lineTo(17,63);side.close();color(Color.rgb(173,81,22));c.drawPath(side,q);
                    android.graphics.Path side2=new android.graphics.Path();side2.moveTo(83,27);side2.lineTo(50,46);side2.lineTo(50,82);side2.lineTo(83,63);side2.close();color(Color.rgb(111,45,13));c.drawPath(side2,q);
                    oval(c,39,20,46,27,black);oval(c,57,29,64,36,black);oval(c,30,47,37,54,light);oval(c,45,57,52,64,light);oval(c,63,46,70,53,light);break;
                case 2:
                    gradient(c,37,38,63,78,6,light,bronze);oval(c,29,25,71,46,gold);
                    android.graphics.Path crown=new android.graphics.Path();crown.moveTo(28,38);crown.lineTo(22,13);crown.lineTo(42,27);crown.lineTo(50,7);crown.lineTo(58,27);crown.lineTo(78,13);crown.lineTo(72,38);crown.close();color(gold);c.drawPath(crown,q);
                    oval(c,21,75,79,86,bronze);break;
                case 3:
                    gradient(c,23,20,77,76,8,gold,bronze);box(c,31,32,69,69,4,Color.rgb(121,24,14));box(c,40,37,60,65,3,Color.rgb(220,54,24));break;
                case 4:
                    gradient(c,20,15,80,78,8,light,bronze);box(c,25,21,75,73,6,Color.rgb(241,224,194));
                    for(int i=0;i<5;i++){oval(c,32+(i%2)*28,28+(i/2)*18,39+(i%2)*28,35+(i/2)*18,black);}break;
                case 5:
                    oval(c,17,7,83,79,gold);oval(c,23,13,77,73,black);oval(c,31,21,69,65,bronze);oval(c,43,29,57,44,light);box(c,35,46,65,68,12,bronze);break;
                case 7:
                    gradient(c,12,27,88,72,8,light,bronze);box(c,18,33,82,67,5,black);oval(c,25,39,43,57,gold);box(c,51,40,75,44,2,gold);box(c,51,49,69,53,2,gold);break;
                case 8:
                    for(int i=0;i<3;i++){q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(4-i);q.setColor(i==0?gold:light);c.drawRoundRect(new android.graphics.RectF(25+i*6,13+i*5,75-i*6,76-i*5),7,7,q);}q.setStyle(Paint.Style.FILL);
                    android.graphics.Path star=new android.graphics.Path();star.moveTo(50,12);star.lineTo(59,39);star.lineTo(82,49);star.lineTo(59,57);star.lineTo(50,83);star.lineTo(41,57);star.lineTo(18,49);star.lineTo(41,39);star.close();color(gold);c.drawPath(star,q);break;
            }
            c.restore();
        }
    }

    private VideoView homeBackgroundVideo;

    private void baseHomeWithVideoBackground(){
        FrameLayout host=new FrameLayout(this);
        host.setBackgroundColor(Color.BLACK);
        FullscreenVideoView video=new FullscreenVideoView(this);
        homeBackgroundVideo=video;
        video.setZOrderOnTop(false);
        host.addView(video,new FrameLayout.LayoutParams(-1,-1));
        View readabilityShade=new View(this);
        readabilityShade.setBackgroundColor(Color.argb(42,0,0,0));
        host.addView(readabilityShade,new FrameLayout.LayoutParams(-1,-1));
        root=col();
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        ScrollView sc=new ScrollView(this);
        sc.setFillViewport(true);
        sc.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout p=col();
        p.setBackgroundColor(Color.TRANSPARENT);
        p.setPadding(dp(20),dp(18),dp(20),dp(24));
        sc.addView(p);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        host.addView(root,new FrameLayout.LayoutParams(-1,-1));
        setContentView(host);
        root.setTag(p);
        try{
            File clip=copyStoreAssetToCache("home-background.mp4");
            video.setOnPreparedListener(player->{
                try{player.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);}
                catch(Exception ignored){}
                player.setLooping(true);
                player.setVolume(0f,0f);
                video.start();
            });
            video.setOnCompletionListener(player->{video.seekTo(0);video.start();});
            video.setOnErrorListener((player,what,extra)->{
                Toast.makeText(this,"تعذر تشغيل خلفية الواجهة",Toast.LENGTH_SHORT).show();
                return true;
            });
            video.setVideoPath(clip.getAbsolutePath());
        }catch(Exception error){
            Toast.makeText(this,"تعذر تحميل خلفية الواجهة",Toast.LENGTH_SHORT).show();
        }
    }

    private void showHome(){
        storeOpen=false;
        activeStoreStage=null;
        getWindow().getDecorView().setSystemUiVisibility(0);
        baseHomeWithVideoBackground();
        LinearLayout p=page();p.setPadding(dp(12),dp(8),dp(12),dp(14));
        // Separate compact wallets. Balances are placeholders until server wallet/auth is integrated.
        LinearLayout top=row();top.setPadding(dp(2),dp(3),dp(2),dp(3));
        TextView settings=txt("⚙",19,Color.rgb(205,210,218),true);
        top.addView(settings,new LinearLayout.LayoutParams(dp(34),dp(38)));
        settings.setOnClickListener(v->showSettingsDialog());
        TextView shop=txt("🛒",17,GOLD,true);
        top.addView(shop,new LinearLayout.LayoutParams(dp(34),dp(38)));
        shop.setOnClickListener(v->openStoreWithIntro());
        LinearLayout diamond=walletPill("0",true);
        LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(0,dp(36),1f);
        dlp.setMargins(dp(3),0,dp(3),0);top.addView(diamond,dlp);
        diamond.setOnClickListener(v->showWalletShop());
        LinearLayout gold=walletPill("4.3K",false);
        LinearLayout.LayoutParams glp=new LinearLayout.LayoutParams(0,dp(36),1f);
        glp.setMargins(dp(3),0,0,0);top.addView(gold,glp);
        gold.setOnClickListener(v->showWalletShop());
        add(p,top,42);gap(p,12);
        // Main brand panel.
        // Floating brand lockup: preserve the logo and both text lines, remove only its panel.
        LinearLayout hero=col();hero.setGravity(Gravity.CENTER);
        hero.setPadding(0,dp(8),0,dp(8));
        hero.setBackgroundColor(Color.TRANSPARENT);
        logo(hero,112);add(hero,txt("HALA MANOPLY",20,Color.WHITE,true),32);
        add(hero,txt("ASHURIAN STUDIO  •  SOCIAL GAMES",8,GOLD,true),20);
        add(p,hero,180);breathe(hero,250);gap(p,14);
        add(p,txt(tr("اختر لعبتك","Choose a game"),18,Color.WHITE,true),30);
        add(p,txt(tr(tr("أربع تجارب — عالم واحد","Four experiences — one world"),"Four games — one world"),10,MUTED,false),20);gap(p,8);
        LinearLayout r1=row();
        r1.addView(lobbyTile("Screenshot_20261214-220851~4.jpg","MANOPOLY",tr("مانوبولي","Manopoly"),Color.rgb(218,153,37),()->Toast.makeText(this,tr("مانوبولي — واجهة اللعبة قيد التطوير","Manopoly game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        r1.addView(new View(this),new LinearLayout.LayoutParams(dp(10),1));
        r1.addView(lobbyTile("Screenshot_20261214-220851~5.jpg","DOMINO",tr("دومينو","Domino"),Color.rgb(23,151,197),()->Toast.makeText(this,tr("الدومينو — واجهة اللعبة قيد التطوير","Domino game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        add(p,r1,160);reveal(r1,100);gap(p,9);
        LinearLayout r2=row();
        r2.addView(lobbyTile("Screenshot_20261214-220851~3.jpg","TABLE",tr("الطاولة","Table"),Color.rgb(36,151,76),()->Toast.makeText(this,tr("الطاولة — واجهة اللعبة قيد التطوير","Table game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        r2.addView(new View(this),new LinearLayout.LayoutParams(dp(10),1));
        r2.addView(lobbyTile("Screenshot_20261214-220851~2.jpg","CHESS",tr("الشطرنج","Chess"),Color.rgb(139,82,177),()->Toast.makeText(this,tr("الشطرنج — واجهة اللعبة قيد التطوير","Chess game screen is under development"),0).show()),new LinearLayout.LayoutParams(0,dp(160),1));
        add(p,r2,160);reveal(r2,220);gap(p,10);
        addBottomNavigation(3);
        if(guestMode){gap(p,5);add(p,txt(tr("وضع الضيف • أنشئ حساباً لحفظ تقدمك","Guest mode • Create an account to save progress"),9,GOLD,false),20);}
        animateScreenIn();
    }

    // Capture store taps at Activity level. This avoids SurfaceView/VideoView
    // overlay dispatch differences across Android vendors and screen sizes.
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        if (storeOpen && storeSelectedCategory == 0 && activeStoreStage != null) {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                storeTouchTarget = hitTestStore(event.getRawX(), event.getRawY());
                storeTouchTracking = storeTouchTarget >= 0;
                if (storeTouchTracking) return true;
            } else if (storeTouchTracking) {
                if (action == android.view.MotionEvent.ACTION_UP) {
                    int target = storeTouchTarget;
                    storeTouchTracking = false;
                    storeTouchTarget = -1;
                    performStoreTarget(target);
                } else if (action == android.view.MotionEvent.ACTION_CANCEL) {
                    storeTouchTracking = false;
                    storeTouchTarget = -1;
                }
                return true;
            }
        }
        return super.dispatchTouchEvent(event);
    }

    private int hitTestStore(float rawX, float rawY) {
        int[] location = new int[2];
        activeStoreStage.getLocationOnScreen(location);
        float x = (rawX - location[0]) / Math.max(1f, activeStoreStage.getWidth());
        float y = (rawY - location[1]) / Math.max(1f, activeStoreStage.getHeight());

        // Top navigation controls; enlarged slightly to cover the complete icons.
        if (y >= 0.005f && y <= 0.105f && x >= 0.025f && x <= 0.19f) return 100;
        if (y >= 0.005f && y <= 0.105f && x >= 0.805f && x <= 0.98f) return 101;

        // Three rows, three columns. Coordinates follow the actual portrait artwork.
        if (y >= 0.155f && y <= 0.345f) {
            if (x >= 0.025f && x <= 0.345f) return 3; // Chess
            if (x >= 0.345f && x <= 0.655f) return 2; // Dice
            if (x >= 0.655f && x <= 0.98f) return 1; // Room backgrounds
        }
        if (y >= 0.345f && y <= 0.545f) {
            if (x >= 0.025f && x <= 0.345f) return 6; // Profile frames
            if (x >= 0.345f && x <= 0.655f) return 5; // Domino
            if (x >= 0.655f && x <= 0.98f) return 4; // Board pieces
        }
        if (y >= 0.545f && y <= 0.765f) {
            if (x >= 0.025f && x <= 0.345f) return 9; // Room entry effects
            if (x >= 0.345f && x <= 0.655f) return 8; // Unique ID
            if (x >= 0.655f && x <= 0.98f) return 7; // Profile backgrounds
        }
        return -1;
    }

    private void performStoreTarget(int target) {
        if (target == 100) {
            storeOpen = false;
            storeSelectedCategory = 0;
            activeStoreStage = null;
            showHome();
        } else if (target == 101) {
            storeOpen = false;
            storeSelectedCategory = 0;
            activeStoreStage = null;
            showHome();
        } else if (target >= 1 && target <= 9) {
            openStoreCategory(target);
        }
    }

    @Override public void onBackPressed(){
        if(storeOpen){
            if(storeSelectedCategory>0){storeSelectedCategory=0;showStore();}
            else {storeOpen=false;showHome();}
            return;
        }
        super.onBackPressed();
    }

    private void animateScreenIn(){
        if(root==null)return;
        root.setAlpha(.72f);
        root.setTranslationY(dp(9));
        root.setScaleX(.985f);root.setScaleY(.985f);
        root.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f).setDuration(360)
            .setInterpolator(new OvershootInterpolator(.85f)).start();
    }


}
