package com.omarayad.manopoly;

import android.app.Activity;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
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
    private void breathe(View v,long delay){
        ObjectAnimator a=ObjectAnimator.ofPropertyValuesHolder(v,
            PropertyValuesHolder.ofFloat(View.SCALE_X,1f,1.018f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y,1f,1.018f),
            PropertyValuesHolder.ofFloat(View.ALPHA,.94f,1f));
        a.setDuration(2400);a.setStartDelay(delay);a.setRepeatCount(ValueAnimator.INFINITE);a.setRepeatMode(ValueAnimator.REVERSE);a.setInterpolator(new AccelerateDecelerateInterpolator());a.start();
    }
    private void reveal(View v,long delay){v.setAlpha(0f);v.setTranslationY(dp(14));v.animate().alpha(1f).translationY(0).setStartDelay(delay).setDuration(420).setInterpolator(new AccelerateDecelerateInterpolator()).start();}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);showSplash();}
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
        reveal(card,0);\n        card.setOnClickListener(v->{v.animate().alpha(.82f).setDuration(90).withEndAction(()->v.animate().alpha(1f).setDuration(130).start()).start();Toast.makeText(this,name+" — سيتم تفعيل اللعب الفعلي ضمن مرحلة الألعاب",0).show();});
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
        LinearLayout nav=row();nav.setGravity(Gravity.CENTER);nav.setPadding(dp(7),dp(7),dp(7),dp(5));
        GradientDrawable navBg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.rgb(25,24,21),Color.rgb(8,9,10)});
        navBg.setCornerRadius(dp(20));navBg.setStroke(dp(1),Color.rgb(112,86,43));nav.setBackground(navBg);
        String[] labels={"الأصدقاء","المجلس","المعركة","مركز الألعاب","الأحداث"};
        String[] icons={"♟","♜","⚔","♛","✦"};
        for(int i=0;i<labels.length;i++){
            final int idx=i; boolean active=i==selected;
            LinearLayout item=col();item.setGravity(Gravity.CENTER);item.setPadding(dp(1),dp(1),dp(1),dp(1));
            TextView glyph=txt(icons[i],active?26:22,active?Color.rgb(255,232,184):Color.rgb(224,218,205),true);
            GradientDrawable iconBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                active?new int[]{Color.rgb(105,78,34),Color.rgb(42,34,22)}:new int[]{Color.rgb(39,39,37),Color.rgb(17,18,18)});
            iconBg.setShape(GradientDrawable.OVAL);iconBg.setStroke(dp(active?2:1),active?Color.rgb(255,220,151):Color.rgb(75,66,49));
            glyph.setBackground(iconBg);
            if(active){glyph.setElevation(dp(12));glyph.setTranslationY(-dp(10));glyph.setShadowLayer(dp(10),0,0,Color.rgb(183,135,57));}
            item.addView(glyph,new LinearLayout.LayoutParams(dp(active?54:43),dp(active?54:43)));
            TextView label=txt(labels[i],9,active?GOLD:Color.rgb(183,179,169),true);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(19));lp.topMargin=dp(3);item.addView(label,lp);
            if(i==0||i==4){
                TextView dot=txt(i==0?"4":"1",8,Color.WHITE,true);
                dot.setBackground(shape(Color.rgb(174,48,39),0,20));dot.setTextSize(8);
                LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(15),dp(15));
                bp.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;bp.leftMargin=dp(13);bp.topMargin=dp(-64);
                item.addView(dot,bp);
            }
            item.setOnClickListener(v->{
                v.animate().scaleX(.88f).scaleY(.88f).setDuration(90)
                 .withEndAction(()->v.animate().scaleX(1.10f).scaleY(1.10f).setDuration(130)
                 .withEndAction(()->v.animate().scaleX(1f).scaleY(1f).setDuration(100).start()).start()).start();
                openNavigation(idx);
            });
            nav.addView(item,new LinearLayout.LayoutParams(0,dp(70),1));
        }
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(80)));
        root.setPadding(dp(9),0,dp(9),dp(7));
    }
    private void openNavigation(int index){
        if(index==3){showHome();return;}
        String[] titles={"الأصدقاء","المجلس","المعركة","مركز الألعاب","الأحداث"};
        String[] descriptions={"قائمة الأصدقاء، طلبات الصداقة وحالة الاتصال","المجلس الاجتماعي والغرف الصوتية والمحادثات","التحديات والمنافسات بين اللاعبين","اختر مانوبولي أو الدومينو أو الشطرنج أو الطاولة","الهدايا والفعاليات والمكافآت اليومية"};
        base();LinearLayout p=page();gap(p,24);
        add(p,txt("HALA MANOPLY",13,GOLD,true),28);gap(p,20);
        add(p,txt(titles[index],27,Color.WHITE,true),52);
        add(p,txt(descriptions[index],13,MUTED,false),42);gap(p,20);
        LinearLayout panel=col();panel.setPadding(dp(18),dp(18),dp(18),dp(18));panel.setBackground(shape(Color.rgb(28,25,20),Color.rgb(111,83,43),20));
        add(panel,txt(index==0?"أصدقاؤك في مكان واحد":index==1?"المجلس الاجتماعي":index==2?"ساحة المنافسة":"آخر الأخبار والهدايا",18,GOLD,true),42);
        add(panel,txt("هذه الواجهة أصبحت مرتبطة بخيارها من الشريط السفلي. سيتم استكمال محتواها التفاعلي وربط الخدمات في المرحلة التالية.",12,Color.LTGRAY,false),72);
        add(p,panel,-2);gap(p,18);add(p,btn("العودة إلى مركز الألعاب",true,this::showHome),52);
        addBottomNavigation(index);
        root.startAnimation(new AlphaAnimation(.65f,1f){{setDuration(260);}});
    }
    private LinearLayout lobbyTile(String symbol,String title,String sub,int c1,int c2,Runnable action){
        LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(8),dp(8),dp(8),dp(10));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c1,c2});
        bg.setCornerRadius(dp(22));bg.setStroke(dp(1),Color.argb(150,255,255,255));tile.setBackground(bg);tile.setElevation(dp(7));
        TextView art=txt(symbol,54,Color.WHITE,true);
        GradientDrawable artBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(255,255,255),Color.rgb(235,228,211)});
        artBg.setCornerRadius(dp(16));art.setBackground(artBg);art.setElevation(dp(3));
        LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(102));tile.addView(art,ap);
        gap(tile,8);TextView name=txt(title,17,Color.WHITE,true);name.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);add(tile,name,28);
        TextView desc=txt(sub,11,Color.argb(235,255,255,255),false);desc.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);add(tile,desc,22);
        reveal(tile,80);tile.setOnClickListener(v->{v.animate().alpha(.86f).setDuration(80).withEndAction(()->v.animate().alpha(1f).setDuration(120).start()).start();action.run();});
        return tile;
    }
    private void showHome(){
        base();LinearLayout p=page();p.setPadding(dp(12),dp(8),dp(12),dp(14));
        // Compact top status strip, matching the reference screen hierarchy.
        LinearLayout top=row();top.setPadding(dp(7),dp(4),dp(7),dp(4));
        TextView settings=txt("⚙",19,Color.WHITE,true);top.addView(settings,new LinearLayout.LayoutParams(dp(34),dp(36)));
        TextView shop=txt("♜",18,GOLD,true);top.addView(shop,new LinearLayout.LayoutParams(dp(34),dp(36)));
        TextView plus=txt("+",19,BG,true);plus.setBackground(shape(GOLD,0,20));top.addView(plus,new LinearLayout.LayoutParams(dp(28),dp(28)));
        TextView coins=txt("◆ 0",11,GOLD,true);top.addView(coins,new LinearLayout.LayoutParams(dp(53),dp(34)));
        TextView jewel=txt("✦ 0",11,Color.WHITE,true);top.addView(jewel,new LinearLayout.LayoutParams(dp(53),dp(34)));
        View flex=new View(this);top.addView(flex,new LinearLayout.LayoutParams(0,1,1));
        TextView search=txt("⌕",22,Color.WHITE,true);top.addView(search,new LinearLayout.LayoutParams(dp(32),dp(36)));
        TextView avatar=txt(guestMode?"G":"HM",10,Color.WHITE,true);avatar.setBackground(shape(Color.rgb(47,38,25),GOLD,24));top.addView(avatar,new LinearLayout.LayoutParams(dp(34),dp(34)));
        add(p,top,42);gap(p,12);
        // Main brand panel.
        LinearLayout hero=col();hero.setGravity(Gravity.CENTER);hero.setPadding(dp(12),dp(12),dp(12),dp(12));
        GradientDrawable hb=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(52,40,23),Color.rgb(20,20,18),Color.rgb(9,11,12)});
        hb.setCornerRadius(dp(23));hb.setStroke(dp(1),Color.rgb(177,137,70));hero.setBackground(hb);hero.setElevation(dp(12));
        logo(hero,112);add(hero,txt("HALA MANOPLY",20,Color.WHITE,true),32);
        add(hero,txt("ASHURIAN STUDIO  •  SOCIAL GAMES",8,GOLD,true),20);
        add(p,hero,180);breathe(hero,250);gap(p,14);
        add(p,txt("اختر لعبتك",18,Color.WHITE,true),30);
        add(p,txt("أربع تجارب — عالم واحد",10,MUTED,false),20);gap(p,8);
        LinearLayout r1=row();
        r1.addView(lobbyTile("🏙️🎲","MANOPOLY","مانوبولي",Color.rgb(222,157,37),Color.rgb(184,111,18),()->Toast.makeText(this,"مانوبولي — واجهة اللعبة قيد البناء",0).show()),new LinearLayout.LayoutParams(0,dp(166),1));
        r1.addView(new View(this),new LinearLayout.LayoutParams(dp(9),1));
        r1.addView(lobbyTile("⚫⚪","DOMINO","دومينو",Color.rgb(26,157,204),Color.rgb(12,113,160),()->Toast.makeText(this,"الدومينو — واجهة اللعبة قيد البناء",0).show()),new LinearLayout.LayoutParams(0,dp(166),1));
        add(p,r1,166);reveal(r1,100);gap(p,10);
        LinearLayout r2=row();
        r2.addView(lobbyTile("🎲⚪","TABLE","الطاولة",Color.rgb(38,160,79),Color.rgb(17,116,54),()->Toast.makeText(this,"الطاولة — واجهة اللعبة قيد البناء",0).show()),new LinearLayout.LayoutParams(0,dp(166),1));
        r2.addView(new View(this),new LinearLayout.LayoutParams(dp(9),1));
        r2.addView(lobbyTile("♟️👑","CHESS","الشطرنج",Color.rgb(143,87,184),Color.rgb(99,52,143),()->Toast.makeText(this,"الشطرنج — واجهة اللعبة قيد البناء",0).show()),new LinearLayout.LayoutParams(0,dp(166),1));
        add(p,r2,166);reveal(r2,220);gap(p,14);
        // Three compact quick actions sit above the five-tab navigation, like the reference.
        LinearLayout quick=row();quick.setPadding(dp(8),dp(5),dp(8),dp(5));
        quick.setBackground(shape(Color.rgb(23,24,22),Color.rgb(89,72,43),22));
        String[] quickNames={"الغرف","الأصدقاء","المتجر"};
        for(int i=0;i<quickNames.length;i++){
            final int k=i;TextView q=txt(quickNames[i],10,i==1?GOLD:Color.WHITE,true);
            quick.addView(q,new LinearLayout.LayoutParams(0,dp(35),1));
            q.setOnClickListener(v->openNavigation(k==0?1:k==1?0:4));
        }
        add(p,quick,45);quick.setElevation(dp(7));reveal(quick,320);gap(p,8);
        addBottomNavigation(3);
        if(guestMode){gap(p,5);add(p,txt("وضع الضيف • أنشئ حساباً لحفظ تقدمك",9,GOLD,false),20);}
        root.startAnimation(new AlphaAnimation(.72f,1f){{setDuration(360);}});
    }

}
