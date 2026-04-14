package com.fintech.nova;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.airbnb.lottie.LottieAnimationView;

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.ViewHolder> {

    private final String[] titles = {
            "Welcome to Nova",
            "Bank-Grade Security",
            "Smart Insights"
    };

    private final String[] descriptions = {
            "Experience high-end Fintech tailored for Pakistan.",
            "Your transactions are encrypted and protected with international security standards.",
            "Monitor your spending with minimalist and abstract money flow tracking."
    };

    private final int[] animations = {
            R.raw.nova_splash,
            R.raw.secure_shield,
            R.raw.money_flow
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Layout file ka naam check kar lein: item_onboarding_screen.xml
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_onboarding_screen, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.title.setText(titles[position]);
        holder.description.setText(descriptions[position]);

        // Optimized Animation Loading
        holder.lottieAnimation.setAnimation(animations[position]);
        holder.lottieAnimation.setRepeatCount(Integer.MAX_VALUE); // Loop chalta rahega
        holder.lottieAnimation.playAnimation();
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, description;
        LottieAnimationView lottieAnimation;

        ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            description = itemView.findViewById(R.id.tvDescription);
            lottieAnimation = itemView.findViewById(R.id.lottieOnboardingLogo);
        }
    }
}