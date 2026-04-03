package com.example.attachmentapplication.admin;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.attachmentapplication.R;
import com.example.attachmentapplication.student.MessageDetails;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MessageListAdapter extends ArrayAdapter<MessageDetails> {

    public MessageListAdapter(Context context, List<MessageDetails> messages) {
        super(context, 0, messages);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.message_list_item, parent, false);
        }

        MessageDetails message = getItem(position);

        TextView regNoTextView = convertView.findViewById(R.id.regNoTextView);
        TextView messageTextView = convertView.findViewById(R.id.messageTextView);
        TextView sentDateTextView = convertView.findViewById(R.id.sentDateTextView);

        assert message != null;
        regNoTextView.setText("Reg No "+message.getRegNo());
        messageTextView.setText("Message "+message.getMessage());


        // Format the sent date and set it to the TextView
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String formattedDate = dateFormat.format(message.getSentDate());
        sentDateTextView.setText(formattedDate);
        return convertView;
    }
}
