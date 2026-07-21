package com.deniyitunji.androidassignments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MessageFragment extends Fragment {

    public static final String MESSAGE_KEY = "message";
    public static final String ID_KEY = "id";
    public static final int DELETE_RESULT_CODE = 55;

    // Null if we're on a phone; non-null if we're on a tablet
    @Nullable private ChatWindow parentActivity;

    public MessageFragment() {
        this.parentActivity = null;
    }

    public MessageFragment(@Nullable ChatWindow parent) {
        this.parentActivity = parent;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_message_details, container, false);

        TextView messageTextView = view.findViewById(R.id.messageTextView);
        TextView idTextView = view.findViewById(R.id.messageIdTextView);
        Button deleteButton = view.findViewById(R.id.deleteMessageButton);

        Bundle args = getArguments();
        String message = "";
        long id = -1;
        if (args != null) {
            message = args.getString(MESSAGE_KEY, "");
            id = args.getLong(ID_KEY, -1);
        }

        messageTextView.setText(message);
        idTextView.setText("Database ID: " + id);

        final long finalId = id;
        deleteButton.setOnClickListener(v -> {
            if (parentActivity == null) {
                // Running on a phone — return result to ChatWindow
                Intent resultIntent = new Intent();
                resultIntent.putExtra(ID_KEY, finalId);
                if (getActivity() != null) {
                    getActivity().setResult(DELETE_RESULT_CODE, resultIntent);
                    getActivity().finish();
                }
            } else {
                // Running on a tablet — call ChatWindow directly
                parentActivity.deleteMessageById(finalId);
                parentActivity.getSupportFragmentManager()
                        .beginTransaction()
                        .remove(MessageFragment.this)
                        .commit();
            }
        });

        return view;
    }
}