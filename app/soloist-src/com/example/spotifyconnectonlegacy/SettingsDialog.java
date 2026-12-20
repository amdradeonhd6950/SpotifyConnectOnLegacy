package com.example.spotifyconnectonlegacy;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/** Shared settings surface built with Android 4.0 widgets. */
final class SettingsDialog extends Dialog {
    private static final int SURFACE = 0xFF202221;
    private static final int CONTROL = 0xFF303330;
    private static final int HIGHLIGHT = 0xFF414641;
    private static final int SELECTED = 0xFF233E2D;
    private static final int ACCENT = 0xFF1ED760;
    private static final int TEXT = 0xFFF5F6F5;
    private static final int SECONDARY = 0xFFBDC4BE;
    private static final int DARK = 0xFF102017;
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;

    private final LinearLayout panel;
    private final LinearLayout body;
    private final LinearLayout actions;
    private final ScrollView scroll;

    SettingsDialog(Activity activity, String title) {
        super(activity, android.os.Build.VERSION.SDK_INT >= 14
                ? android.R.style.Theme_Holo_Dialog_NoActionBar
                : android.R.style.Theme_Dialog);
        setTitle(title);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        window.setBackgroundDrawableResource(android.R.color.transparent);
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.dimAmount = 0.64f;
        window.setAttributes(attributes);
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        setCanceledOnTouchOutside(true);

        panel = new LinearLayout(getContext()) {
            @Override protected void onConfigurationChanged(Configuration configuration) {
                super.onConfigurationChanged(configuration);
                updateWindowWidth();
            }
        };
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundDrawable(shape(SURFACE, 20));
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));

        TextView heading = label(title, 20, TEXT);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(dp(4), 0, dp(4), dp(12));
        panel.addView(heading, new LinearLayout.LayoutParams(MATCH, WRAP));

        body = column();
        scroll = new ScrollView(getContext());
        scroll.setVerticalFadingEdgeEnabled(false);
        if (android.os.Build.VERSION.SDK_INT < 19) scroll.setScrollbarFadingEnabled(false);
        scroll.addView(body, new ScrollView.LayoutParams(MATCH, WRAP));
        panel.addView(scroll, new LinearLayout.LayoutParams(MATCH, WRAP, 1f));

        actions = new LinearLayout(getContext());
        actions.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        actions.setPadding(0, dp(12), 0, 0);
        actions.setVisibility(View.GONE);
        panel.addView(actions, new LinearLayout.LayoutParams(MATCH, WRAP));
        setContentView(panel);
    }

    @Override protected void onStart() {
        super.onStart();
        AppFont.apply(panel, AppFont.current(getContext()));
        updateWindowWidth();
    }

    private void updateWindowWidth() {
        int availableDp = android.os.Build.VERSION.SDK_INT >= 13
                ? getContext().getResources().getConfiguration().screenWidthDp : 0;
        int available = availableDp > 0 ? dp(availableDp)
                : getContext().getResources().getDisplayMetrics().widthPixels;
        int width = Math.min(dp(460), Math.max(1, available - dp(32)));
        getWindow().setLayout(width, WRAP);
    }

    void addControl(View view, int topSpace) {
        addControl(view, topSpace, WRAP);
    }

    void addControl(View view, int topSpace, int height) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(MATCH, height);
        layout.topMargin = dp(topSpace);
        body.addView(view, layout);
    }

    TextView addLabel(String text, int topSpace) {
        TextView label = label(text, 14, SECONDARY);
        label.setPadding(dp(4), 0, dp(4), 0);
        addControl(label, topSpace);
        return label;
    }

    Button addAction(String text, boolean primary, View.OnClickListener listener) {
        Button button = button(text);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(primary ? DARK : TEXT);
        button.setBackgroundDrawable(primary
                ? buttonBackground(ACCENT, 0xFF70ED9B, 14)
                : buttonBackground(CONTROL, HIGHLIGHT, 14));
        button.setOnClickListener(listener);
        actions.setVisibility(View.VISIBLE);
        if (actions.getChildCount() == 1) {
            Button first = (Button) actions.getChildAt(0);
            first.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1f));
        }
        boolean paired = actions.getChildCount() > 0;
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(
                paired ? 0 : WRAP, WRAP, paired ? 1f : 0f);
        if (paired) layout.leftMargin = dp(8);
        actions.addView(button, layout);
        return button;
    }

    void addCloseAction(String text) {
        addAction(text, false, view -> dismiss());
    }

    CheckBox addToggle(String text, boolean checked, int topSpace) {
        CheckBox toggle = new CheckBox(getContext());
        toggle.setButtonDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        toggle.setText(text);
        toggle.setTextSize(15);
        toggle.setTextColor(TEXT);
        toggle.setGravity(Gravity.CENTER_VERTICAL);
        toggle.setMinHeight(dp(54));
        toggle.setPadding(dp(12), dp(8), dp(12), dp(8));
        toggle.setCompoundDrawablePadding(dp(12));
        StateListDrawable indicator = new StateListDrawable();
        indicator.addState(new int[]{android.R.attr.state_checked}, switchIndicator(true));
        indicator.addState(new int[0], switchIndicator(false));
        indicator.setBounds(0, 0, dp(36), dp(22));
        toggle.setCompoundDrawables(null, null, indicator, null);
        toggle.setBackgroundDrawable(buttonBackground(CONTROL, HIGHLIGHT, 12));
        toggle.setChecked(checked);
        addControl(toggle, topSpace);
        return toggle;
    }

    void addChoices(String[] labels, int selected, android.content.DialogInterface.OnClickListener listener) {
        for (int index = 0; index < labels.length; index++) {
            final int choice = index;
            final View row;
            if (selected >= 0) {
                RadioButton radio = new RadioButton(getContext());
                radio.setButtonDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                radio.setText(labels[index]);
                radio.setTextColor(index == selected ? ACCENT : TEXT);
                radio.setTextSize(15);
                radio.setGravity(Gravity.CENTER_VERTICAL);
                radio.setMinHeight(dp(48));
                radio.setPadding(dp(12), dp(8), dp(12), dp(8));
                radio.setCompoundDrawablePadding(dp(10));
                Drawable indicator = radioIndicator(index == selected);
                indicator.setBounds(0, 0, dp(18), dp(18));
                radio.setCompoundDrawables(indicator, null, null, null);
                radio.setChecked(index == selected);
                radio.setBackgroundDrawable(buttonBackground(
                        index == selected ? SELECTED : CONTROL, HIGHLIGHT, 12));
                row = radio;
            } else {
                Button button = button(labels[index]);
                button.setGravity(Gravity.CENTER_VERTICAL);
                button.setBackgroundDrawable(buttonBackground(CONTROL, HIGHLIGHT, 12));
                row = button;
            }
            row.setOnClickListener(view -> listener.onClick(this, choice));
            addControl(row, index == 0 ? 0 : 5);
            if (index == selected) {
                scroll.post(() -> {
                    if (row.getBottom() > scroll.getHeight()) scroll.scrollTo(0, row.getTop());
                });
            }
        }
    }

    RadioButton[] addChoiceGrid(String[] labels, int selected) {
        RadioButton[] choices = new RadioButton[labels.length];
        int columns = getContext().getResources().getConfiguration().fontScale > 1.25f
                || getContext().getResources().getDisplayMetrics().widthPixels < dp(340) ? 2 : 4;
        for (int first = 0; first < labels.length; first += columns) {
            LinearLayout row = new LinearLayout(getContext());
            for (int index = first; index < Math.min(first + columns, labels.length); index++) {
                RadioButton choice = new RadioButton(getContext());
                choice.setButtonDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
                choice.setText(labels[index]);
                choice.setTextSize(14);
                choice.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                choice.setGravity(Gravity.CENTER);
                choice.setMinWidth(0);
                choice.setMinHeight(dp(48));
                choice.setPadding(dp(3), dp(6), dp(3), dp(6));
                choice.setTextColor(new ColorStateList(
                        new int[][]{new int[]{android.R.attr.state_checked}, new int[0]},
                        new int[]{ACCENT, TEXT}));
                StateListDrawable background = new StateListDrawable();
                background.addState(new int[]{android.R.attr.state_pressed}, shape(HIGHLIGHT, 12));
                background.addState(new int[]{android.R.attr.state_focused}, shape(HIGHLIGHT, 12));
                background.addState(new int[]{android.R.attr.state_checked}, shape(SELECTED, 12));
                background.addState(new int[0], shape(CONTROL, 12));
                choice.setBackgroundDrawable(background);
                choice.setChecked(index == selected);
                choice.setOnClickListener(view -> {
                    for (RadioButton item : choices) item.setChecked(item == choice);
                });
                choices[index] = choice;
                LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(0, MATCH, 1f);
                if (index > first) layout.leftMargin = dp(6);
                row.addView(choice, layout);
            }
            addControl(row, 6);
        }
        return choices;
    }

    void styleProgress(ProgressBar progress) {
        // ICS positions its thumb and track as a pair using the theme's drawables.
        if (progress instanceof SeekBar && android.os.Build.VERSION.SDK_INT < 19) return;
        GradientDrawable track = shape(CONTROL, 3);
        GradientDrawable bar = shape(ACCENT, 3);
        track.setSize(dp(1), dp(6));
        bar.setSize(dp(1), dp(6));
        ClipDrawable fill = new ClipDrawable(bar, Gravity.LEFT, ClipDrawable.HORIZONTAL);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{track, fill});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.progress);
        progress.setProgressDrawable(layers);
        if (progress instanceof SeekBar) {
            SeekBar slider = (SeekBar) progress;
            GradientDrawable thumb = shape(ACCENT, 10);
            thumb.setSize(dp(18), dp(18));
            slider.setThumb(thumb);
            slider.setThumbOffset(dp(9));
            slider.setPadding(dp(12), 0, dp(12), 0);
        }
    }

    void styleInput(TextView input) {
        input.setTextSize(16);
        input.setTextColor(TEXT);
        input.setMinHeight(dp(50));
        StateListDrawable background = new StateListDrawable();
        GradientDrawable focused = shape(CONTROL, 12);
        focused.setStroke(dp(1), ACCENT);
        background.addState(new int[]{android.R.attr.state_focused}, focused);
        background.addState(new int[0], shape(CONTROL, 12));
        input.setBackgroundDrawable(background);
        input.setPadding(dp(12), dp(8), dp(12), dp(8));
    }

    private Drawable radioIndicator(boolean checked) {
        GradientDrawable ring = shape(checked ? SELECTED : Color.TRANSPARENT, 9);
        ring.setStroke(dp(checked ? 4 : 2), checked ? ACCENT : SECONDARY);
        return ring;
    }

    private Drawable switchIndicator(boolean checked) {
        GradientDrawable track = shape(checked ? ACCENT : 0xFF646C65, 11);
        GradientDrawable thumb = shape(checked ? DARK : TEXT, 8);
        LayerDrawable indicator = new LayerDrawable(new Drawable[]{track, thumb});
        indicator.setLayerInset(1, dp(checked ? 17 : 3), dp(3), dp(checked ? 3 : 17), dp(3));
        return indicator;
    }

    private Button button(String text) {
        Button button = new Button(getContext());
        button.setText(text);
        if (android.os.Build.VERSION.SDK_INT >= 14) button.setAllCaps(false);
        button.setTextSize(14);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(TEXT);
        button.setMinimumWidth(0);
        button.setMinWidth(0);
        button.setMinHeight(dp(48));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        return button;
    }

    private TextView label(String text, int size, int color) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private StateListDrawable buttonBackground(int normal, int active, int radius) {
        StateListDrawable background = new StateListDrawable();
        background.addState(new int[]{android.R.attr.state_pressed}, shape(active, radius));
        background.addState(new int[]{android.R.attr.state_focused}, shape(active, radius));
        background.addState(new int[0], shape(normal, radius));
        return background;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getContext().getResources().getDisplayMetrics().density);
    }
}
