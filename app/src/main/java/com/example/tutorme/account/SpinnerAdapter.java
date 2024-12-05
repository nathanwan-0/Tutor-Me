package com.example.tutorme.account;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.tutorme.R;

public class SpinnerAdapter extends BaseAdapter {


    Context context;
    int[] icons;
    String[] roles;
    LayoutInflater inflter;

    public SpinnerAdapter(Context applicationContext, int[] icons, String[] roles) {
        this.context = applicationContext;
        this.icons = icons;
        this.roles = roles;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return icons.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.item_role, null);
        ImageView icon = view.findViewById(R.id.role_image);
        TextView names = view.findViewById(R.id.tv_item_role);
        ImageView arrowIcon = view.findViewById(R.id.arrowIcon);

        icon.setImageResource(icons[i]);
        names.setText(roles[i]);

        return view;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflter.inflate(R.layout.item_role, parent, false);
        }
        ImageView icon = convertView.findViewById(R.id.role_image);
        TextView names = convertView.findViewById(R.id.tv_item_role);

        icon.setImageResource(icons[position]);
        names.setText(roles[position]);

        // Optional: Adjust dropdown item size
        convertView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 150));


        return convertView;
    }


}
