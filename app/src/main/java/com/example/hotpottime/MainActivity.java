package com.example.hotpottime;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import java.util.Collections;
import java.util.Comparator;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private IngredientAdapter adapter;
    private SearchView searchView;

    // 两个列表：一个存所有数据，一个存当前显示的数据
    private List<Ingredient> fullIngredientList;
    private List<Ingredient> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initData();

        // 默认显示全部
        displayList = new ArrayList<>(fullIngredientList);

        recyclerView = findViewById(R.id.rvIngredients);
        searchView = findViewById(R.id.searchView);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setItemAnimator(null);

        adapter = new IngredientAdapter(displayList, this);
        recyclerView.setAdapter(adapter);

        // 设置搜索监听
        setupSearch();
    }

    private void setupSearch() {
        // 去掉搜索框下的下划线
        searchView.findViewById(androidx.appcompat.R.id.search_plate).setBackground(null);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    private void filter(String text) {
        List<Ingredient> filteredList = new ArrayList<>();

        // 1. 筛选数据
        if (text.isEmpty()) {
            filteredList.addAll(fullIngredientList);
        } else {
            for (Ingredient item : fullIngredientList) {
                // 这里加个判空，防止崩溃
                if (item.getName() != null && item.getName().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
        }

        // === 核心修复：强制排序 ===
        // 这里的逻辑和 Adapter 里的一模一样：正在煮/熟了的 > 闲置的 > 原始顺序
        Collections.sort(filteredList, new Comparator<Ingredient>() {
            @Override
            public int compare(Ingredient o1, Ingredient o2) {
                boolean o1Active = o1.isCooking() || o1.isReady();
                boolean o2Active = o2.isCooking() || o2.isReady();

                // 谁是“活跃”状态，谁排前面
                if (o1Active && !o2Active) return -1;
                if (!o1Active && o2Active) return 1;

                // 状态一样，按原始菜单顺序排
                return Integer.compare(o1.getOriginalIndex(), o2.getOriginalIndex());
            }
        });
        // ========================

        // 2. 更新列表
        adapter.setFilteredList(filteredList);
    }

    private void initData() {
        fullIngredientList = new ArrayList<>();

        // === 🥩 肉食动物区 ===
        fullIngredientList.add(new Ingredient("极品肥牛", "\uD83D\uDC2E", 15));
        fullIngredientList.add(new Ingredient("极品羊肉", "\uD83D\uDC0F", 15));
        fullIngredientList.add(new Ingredient("麻辣牛肉", "🌶️\uD83D\uDC2E", 180));
        fullIngredientList.add(new Ingredient("嫩滑肉片", "🥩", 120));
        fullIngredientList.add(new Ingredient("雪花和牛", "🥩", 10)); // 贵的一般烫快点
        fullIngredientList.add(new Ingredient("五花肉", "\uD83D\uDC16", 120));
//        fullIngredientList.add(new Ingredient("松板肉", "🥓", 120));
        fullIngredientList.add(new Ingredient("午餐肉", "\uD83D\uDC16🥫", 120));
        fullIngredientList.add(new Ingredient("小香肠", "🌭", 180));
        fullIngredientList.add(new Ingredient("小酥肉", "\uD83D\uDCA5\uD83D\uDC16", 60));
        fullIngredientList.add(new Ingredient("牛蛙", "🐸", 360)); // 6分钟

        // === 🥢 内脏一绝区 ===
        fullIngredientList.add(new Ingredient("鲜毛肚", "\uD83D\uDC16🥓", 9));
        fullIngredientList.add(new Ingredient("鲜鸭肠", "🦆🥢", 10));
        fullIngredientList.add(new Ingredient("鲜鹅肠", "\uD83E\uDEBF🥢", 15));
        fullIngredientList.add(new Ingredient("鲜黄喉", "\uD83E\uDEC0", 30));
        fullIngredientList.add(new Ingredient("千层肚", "\uD83D\uDC2E\uD83C\uDF2B", 15));
        fullIngredientList.add(new Ingredient("猪脑花", "\uD83D\uDC16🧠", 600)); // 10分钟
        fullIngredientList.add(new Ingredient("鲜鸭血", "🦆🩸", 480)); // 8分钟
        fullIngredientList.add(new Ingredient("鲜猪血", "\uD83D\uDC16🩸", 300));
        fullIngredientList.add(new Ingredient("鸡肾/鸡腰", "🐓\uD83E\uDED8", 180));
        fullIngredientList.add(new Ingredient("猪肝", "\uD83D\uDC16🥓", 20));
        fullIngredientList.add(new Ingredient("腰片", "\uD83D\uDC16\uD83E\uDED8", 20));
        fullIngredientList.add(new Ingredient("去骨鸭掌", "🦆\uD83E\uDEF1", 300));
        fullIngredientList.add(new Ingredient("无骨凤爪", "🐓\uD83E\uDEF1", 300));
        fullIngredientList.add(new Ingredient("肥肠/大肠", "\uD83D\uDC16🥢", 300)); // 熟的也要煮透

        // === 🍡 丸滑豆制品 ===
        fullIngredientList.add(new Ingredient("招牌虾滑", "🦐", 180));
        fullIngredientList.add(new Ingredient("手打牛肉丸", "\uD83D\uDC2E🍘", 300));
        fullIngredientList.add(new Ingredient("潮汕牛筋丸", "\uD83D\uDC2E🍘", 300));
        fullIngredientList.add(new Ingredient("鱼丸", "🐟🍘", 180));
        fullIngredientList.add(new Ingredient("蟹柳", "🦀", 60));
        fullIngredientList.add(new Ingredient("蛋饺", "🥟", 180));
        fullIngredientList.add(new Ingredient("鹌鹑蛋", "🥚", 60));
        fullIngredientList.add(new Ingredient("响铃卷", "📜", 3));
        fullIngredientList.add(new Ingredient("炸腐竹", "\uD83E\uDDE8", 60));
        fullIngredientList.add(new Ingredient("鲜豆腐", "⬜", 180));
        fullIngredientList.add(new Ingredient("冻豆腐", "🧊⬜", 180));
        fullIngredientList.add(new Ingredient("油豆泡", "\uD83D\uDCA5🍘", 60));
        fullIngredientList.add(new Ingredient("魔芋丝", "🍜", 120));

        // === 🥬 绿色健康区 ===
        fullIngredientList.add(new Ingredient("娃娃菜", "🥬", 60));
        fullIngredientList.add(new Ingredient("大白菜", "🥬", 120));
        fullIngredientList.add(new Ingredient("生菜", "🥗", 15));
        fullIngredientList.add(new Ingredient("菠菜", "🍃", 30));
        fullIngredientList.add(new Ingredient("茼蒿", "🌿", 45));
        fullIngredientList.add(new Ingredient("油麦菜", "🥬", 40));
        fullIngredientList.add(new Ingredient("豌豆尖", "🌱", 10)); // 灵魂
        fullIngredientList.add(new Ingredient("香菜", "🌿", 15));
        fullIngredientList.add(new Ingredient("贡菜", "🥒", 180)); // 脆的更好吃
        fullIngredientList.add(new Ingredient("海带苗", "🌊", 15));
        fullIngredientList.add(new Ingredient("厚海带", "🌊", 300));
        fullIngredientList.add(new Ingredient("金针菇", "🍄", 180));
        fullIngredientList.add(new Ingredient("香菇", "🍄", 240));
        fullIngredientList.add(new Ingredient("木耳", "👂", 120));
        fullIngredientList.add(new Ingredient("杏鲍菇", "🍄", 180));

        // === 🥔 根茎主食区 ===
        fullIngredientList.add(new Ingredient("土豆片", "🥔", 120));
//        fullIngredientList.add(new Ingredient("功夫土豆片", "🥔", 30)); // 薄片
        fullIngredientList.add(new Ingredient("藕片", "🕳️", 120));
        fullIngredientList.add(new Ingredient("山药", "🥢", 120));
        fullIngredientList.add(new Ingredient("冬瓜", "🍈", 120));
        fullIngredientList.add(new Ingredient("笋片", "🎍", 120));
        fullIngredientList.add(new Ingredient("宽粉", "🍜", 240));
        fullIngredientList.add(new Ingredient("火锅粉", "🍜", 300));
        fullIngredientList.add(new Ingredient("方便面", "🍜", 120));
        fullIngredientList.add(new Ingredient("年糕", "🍡", 180));

        // === 🦐 海鲜土豪区 ===
        fullIngredientList.add(new Ingredient("巴沙鱼片", "🐟", 60));
        fullIngredientList.add(new Ingredient("脆肉鲩", "🐟", 15)); // 广东特色
        fullIngredientList.add(new Ingredient("基围虾", "🦐", 180));
        fullIngredientList.add(new Ingredient("鲍鱼", "🐚", 300));
        fullIngredientList.add(new Ingredient("带子", "🐚", 180));
        fullIngredientList.add(new Ingredient("生蚝", "🦪", 180));
        fullIngredientList.add(new Ingredient("墨鱼仔", "🦑\uD83E\uDDD2", 180));
        fullIngredientList.add(new Ingredient("鱿鱼圈", "🦑\uD83D\uDC68", 120));

        // 更新原始索引，保证归位
        for (int i = 0; i < fullIngredientList.size(); i++) {
            fullIngredientList.get(i).setOriginalIndex(i);
        }
    }
}