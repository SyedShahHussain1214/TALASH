package com.example.talaash;

import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

public class MainActivity extends AppCompatActivity {

    private int selected = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        final LinearLayout found = findViewById(R.id.wallet);
        final LinearLayout lost = findViewById(R.id.swap);
        final LinearLayout profile = findViewById(R.id.profile);

        final ImageView found_image = findViewById(R.id.wallet_image);
        final ImageView lost_image = findViewById(R.id.swap_image);
        final ImageView profile_image = findViewById(R.id.profile_image);

        final TextView found_text = findViewById(R.id.wallet_text);
        final TextView lost_text = findViewById(R.id.swap_text);
        final TextView profile_text = findViewById(R.id.profile_text);

        // Default Fragment → Found
        loadFragment(FoundFragment.class);

        found.setOnClickListener(v -> {
            if (selected != 1) {
                loadFragment(FoundFragment.class);

                lost_text.setVisibility(View.GONE);
                profile_text.setVisibility(View.GONE);

                lost_image.setImageResource(R.drawable.lost);
                profile_image.setImageResource(R.drawable.profile);

                lost.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));
                profile.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));

                found_text.setVisibility(View.VISIBLE);
                found_image.setImageResource(R.drawable.found_selected);
                found.setBackgroundResource(R.drawable.round_back_profile);

                animateTab(found);
                selected = 1;
            }
        });

        lost.setOnClickListener(v -> {
            if (selected != 2) {
                loadFragment(LostFragment.class);

                found_text.setVisibility(View.GONE);
                profile_text.setVisibility(View.GONE);

                found_image.setImageResource(R.drawable.found);
                profile_image.setImageResource(R.drawable.profile);

                found.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));
                profile.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));

                lost_text.setVisibility(View.VISIBLE);
                lost_image.setImageResource(R.drawable.lost_selected);
                lost.setBackgroundResource(R.drawable.round_back_swap);

                animateTab(lost);
                selected = 2;
            }
        });

        profile.setOnClickListener(v -> {
            if (selected != 3) {
                loadFragment(ProfileFragment.class);

                found_text.setVisibility(View.GONE);
                lost_text.setVisibility(View.GONE);

                found_image.setImageResource(R.drawable.found);
                lost_image.setImageResource(R.drawable.lost);

                found.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));
                lost.setBackgroundColor(ContextCompat.getColor(this, R.color.Tranparent));

                profile_text.setVisibility(View.VISIBLE);
                profile_image.setImageResource(R.drawable.profile_selected);
                profile.setBackgroundResource(R.drawable.round_back_wallet);

                animateTab(profile);
                selected = 3;
            }
        });
    }

    private void loadFragment(Class fragmentClass) {
        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction()
                .replace(R.id.fragmentContainerView, fragmentClass, null)
                .commit();
    }

    private void animateTab(View view) {
        ScaleAnimation scaleAnimation = new ScaleAnimation(
                0.8f, 1.0f,
                1f, 1f,
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, 0.0f);
        scaleAnimation.setDuration(300);
        scaleAnimation.setFillAfter(true);
        view.startAnimation(scaleAnimation);
    }
}
