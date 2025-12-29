package com.example.hotpottime;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.CountDownTimer;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.ViewHolder> {

    private List<Ingredient> ingredientList;
    private Context context;
    // 使用 ID (String) 而不是 position (int) 来管理定时器，因为位置会变
    private Map<String, CountDownTimer> timerMap = new HashMap<>();

    public IngredientAdapter(List<Ingredient> list, Context context) {
        this.ingredientList = list;
        this.context = context;
        // 初始化原始位置
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setOriginalIndex(i);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ingredient item = ingredientList.get(position);

        holder.tvEmoji.setText(item.getEmoji());

        // 根据 item 内部的状态字段来渲染 UI
        if (item.isReady()) {
            // 状态：熟了
            holder.setCardColor(R.color.card_done);
            holder.tvName.setText("吃！");
            holder.tvTimeHint.setVisibility(View.GONE);
        } else if (item.isCooking()) {
            // 状态：正在煮
            holder.setCardColor(R.color.card_cooking);
            holder.tvName.setText(item.getCurrentSecondsLeft() + "s");
            holder.tvTimeHint.setVisibility(View.VISIBLE);
        } else {
            // 状态：闲置
            holder.setCardColor(R.color.white);
            holder.tvName.setText(item.getName());
            holder.tvTimeHint.setText(item.getTotalSeconds() + "秒");
            holder.tvTimeHint.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;
            Ingredient clickedItem = ingredientList.get(currentPos);

            if (clickedItem.isReady()) {
                // 1. 熟了 -> 点击复位
                resetItem(clickedItem);
            } else if (clickedItem.isCooking()) {
                // 2. 正在煮 -> 点击取消 (可选，这里设为直接复位)
                cancelTimer(clickedItem.getId());
                resetItem(clickedItem);
            } else {
                // 3. 闲置 -> 开始煮
                startCooking(clickedItem);
            }
        });
    }

    /**
     * 开始计时逻辑
     */
    private void startCooking(Ingredient item) {
        // 更新状态
        item.setCooking(true);
        item.setReady(false);

        // 启动定时器
        CountDownTimer timer = new CountDownTimer(item.getTotalSeconds() * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                item.setCurrentSecondsLeft(millisUntilFinished / 1000 + 1);
                // 找到当前 item 在列表中的新位置并刷新（只刷新这一项，不重排）
                int pos = ingredientList.indexOf(item);
                if (pos != -1) {
                    notifyItemChanged(pos, "PAYLOAD_TIMER"); // 使用 Payload 避免闪烁
                }
            }

            @Override
            public void onFinish() {
                timerMap.remove(item.getId());
                item.setCooking(false);
                item.setReady(true);

                // 播放提醒
                playAlert();

                // 刷新UI显示为绿色
                int pos = ingredientList.indexOf(item);
                if (pos != -1) notifyItemChanged(pos);
            }
        };

        timerMap.put(item.getId(), timer);
        timer.start();

        // **关键步骤：重新排序并移动 UI**
        sortListAndAnimate();
    }

    /**
     * 复位逻辑
     */
    private void resetItem(Ingredient item) {
        item.setCooking(false);
        item.setReady(false);
        // **关键步骤：重新排序并移动 UI**
        sortListAndAnimate();
    }

    private void cancelTimer(String id) {
        if (timerMap.containsKey(id)) {
            timerMap.get(id).cancel();
            timerMap.remove(id);
        }
    }

    /**
     * 核心排序算法：
     * 1. 正在煮或煮好的 (Active) 排在前面
     * 2. 闲置的 (Idle) 排在后面
     * 3. 同一类中，按 originalIndex 排序 (保证归位时回到最初的相对位置)
     */
    private void sortListAndAnimate() {
        // 使用自定义比较器排序
        Collections.sort(ingredientList, new Comparator<Ingredient>() {
            @Override
            public int compare(Ingredient o1, Ingredient o2) {
                boolean o1Active = o1.isCooking() || o1.isReady();
                boolean o2Active = o2.isCooking() || o2.isReady();

                if (o1Active && !o2Active) return -1; // o1 在前
                if (!o1Active && o2Active) return 1;  // o2 在前

                // 如果状态相同，按原始菜单顺序排
                return Integer.compare(o1.getOriginalIndex(), o2.getOriginalIndex());
            }
        });

        // 通知 RecyclerView 数据已全部改变，重新布局
        // 虽然 notifyDataSetChanged 没有动画，但在涉及大幅度排序时最稳定
        // 如果想要动画，逻辑会非常复杂，这里建议先保证功能准确
        notifyDataSetChanged();
    }

    private void playAlert() {
        Vibrator v = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.vibrate(500);
        ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_ALARM, 100);
        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200);
    }

    @Override
    public int getItemCount() {
        return ingredientList.size();
    }

    // 处理 onBindViewHolder 的重载，防止 notifyItemChanged 导致闪烁
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull List<Object> payloads) {
        if (!payloads.isEmpty()) {
            // 如果只是定时器更新，只更新文字，不重绘背景，节省性能
            Ingredient item = ingredientList.get(position);
            if (item.isCooking()) {
                holder.tvName.setText(item.getCurrentSecondsLeft() + "s");
            }
        } else {
            super.onBindViewHolder(holder, position, payloads);
        }
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvName, tvTimeHint;
        MaterialCardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            tvName = itemView.findViewById(R.id.tvName);
            tvTimeHint = itemView.findViewById(R.id.tvTimeHint);
            cardView = itemView.findViewById(R.id.cardView);
        }

        void setCardColor(int colorResId) {
            cardView.setCardBackgroundColor(ContextCompat.getColor(context, colorResId));
        }
    }

    public void setFilteredList(List<Ingredient> filteredList) {
        this.ingredientList = filteredList;
        notifyDataSetChanged();
    }
}