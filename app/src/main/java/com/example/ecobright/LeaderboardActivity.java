package com.example.ecobright;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    private static final String NODE_USERS = "users";
    private static final String NODE_PROFILE = "profile";
    private static final String NODE_STATS = "stats";
    private static final String FIELD_NAME = "name";
    private static final String FIELD_OVERALL_SCORE = "overallScore";
    private static final int TOP_USER_LIMIT = 10;

    private TextView textViewUserRank;
    private TextView textViewUserScore;
    private TextView textViewEmpty;
    private ListView listViewLeaderboard;

    private DatabaseReference usersReference;
    private String currentUserId;
    private final ArrayList<UserModel> topUsers = new ArrayList<>();
    private LeaderboardAdapter leaderboardAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = currentUser != null ? currentUser.getUid() : null;
        usersReference = FirebaseDatabase.getInstance().getReference().child(NODE_USERS);

        bindViews();
        setupList();
        BottomNavHelper.setupBottomNav(this, R.id.nav_leaderboard_item);
        loadLeaderboard();
    }

    private void bindViews() {
        textViewUserRank = findViewById(R.id.tv_user_rank);
        textViewUserScore = findViewById(R.id.tv_user_score);
        textViewEmpty = findViewById(R.id.tv_leaderboard_empty);
        listViewLeaderboard = findViewById(R.id.list_leaderboard);
    }

    private void setupList() {
        leaderboardAdapter = new LeaderboardAdapter(this, topUsers, currentUserId);
        if (listViewLeaderboard != null) {
            listViewLeaderboard.setAdapter(leaderboardAdapter);
        }
    }

    private void loadLeaderboard() {
        usersReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ArrayList<UserModel> allUsers = new ArrayList<>();

                try {
                    for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                        String userId = userSnapshot.getKey();
                        if (TextUtils.isEmpty(userId)) {
                            continue;
                        }

                        String name = userSnapshot.child(NODE_PROFILE).child(FIELD_NAME).getValue(String.class);
                        int score = readIntField(userSnapshot.child(NODE_STATS).child(FIELD_OVERALL_SCORE));
                        allUsers.add(new UserModel(userId, TextUtils.isEmpty(name) ? getString(R.string.leaderboard_default_user) : name, score));
                    }
                } catch (Exception ignored) {
                    showEmptyState();
                    return;
                }

                if (allUsers.isEmpty()) {
                    showEmptyState();
                    return;
                }

                Collections.sort(allUsers, (a, b) -> Integer.compare(b.score, a.score));
                renderCurrentUserRank(allUsers);
                renderTopUsers(allUsers);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showEmptyState();
            }
        });
    }

    private void renderCurrentUserRank(List<UserModel> allUsers) {
        int rank = 0;
        int score = 0;

        if (!TextUtils.isEmpty(currentUserId)) {
            for (int index = 0; index < allUsers.size(); index++) {
                UserModel user = allUsers.get(index);
                if (currentUserId.equals(user.userId)) {
                    rank = index + 1;
                    score = user.score;
                    break;
                }
            }
        }

        if (textViewUserRank != null) {
            textViewUserRank.setText(rank > 0
                    ? getString(R.string.leaderboard_rank_format, rank)
                    : getString(R.string.leaderboard_rank_unavailable));
        }
        if (textViewUserScore != null) {
            textViewUserScore.setText(getString(R.string.leaderboard_score_format, score));
        }
    }

    private void renderTopUsers(List<UserModel> allUsers) {
        topUsers.clear();
        int limit = Math.min(TOP_USER_LIMIT, allUsers.size());
        topUsers.addAll(allUsers.subList(0, limit));
        leaderboardAdapter.notifyDataSetChanged();

        if (textViewEmpty != null) {
            textViewEmpty.setVisibility(topUsers.isEmpty() ? View.VISIBLE : View.GONE);
        }
        if (listViewLeaderboard != null) {
            listViewLeaderboard.setVisibility(topUsers.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private void showEmptyState() {
        topUsers.clear();
        if (leaderboardAdapter != null) {
            leaderboardAdapter.notifyDataSetChanged();
        }
        if (textViewUserRank != null) {
            textViewUserRank.setText(getString(R.string.leaderboard_rank_unavailable));
        }
        if (textViewUserScore != null) {
            textViewUserScore.setText(getString(R.string.leaderboard_score_zero));
        }
        if (textViewEmpty != null) {
            textViewEmpty.setVisibility(View.VISIBLE);
        }
        if (listViewLeaderboard != null) {
            listViewLeaderboard.setVisibility(View.GONE);
        }
    }

    private int readIntField(DataSnapshot snapshot) {
        Object value = snapshot.getValue();
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    public static final class UserModel {
        public final String userId;
        public final String name;
        public final int score;

        UserModel(String userId, String name, int score) {
            this.userId = userId;
            this.name = name;
            this.score = score;
        }
    }
}
