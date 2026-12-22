package com.cropbridge.config;

import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.util.Locale;

/** Template helper: ${@fmt.inr(amount)} prints Indian-style grouping, e.g. Rs 2,16,647. */
@Component("fmt")
public class FormatHelper {

    private static final Locale INDIA = Locale.forLanguageTag("en-IN");

    public String inr(Number amount) {
        if (amount == null) {
            return "-";
        }
        NumberFormat nf = NumberFormat.getCurrencyInstance(INDIA);
        nf.setMinimumFractionDigits(0);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    public String num(Number value, int decimals) {
        if (value == null) {
            return "-";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(INDIA);
        nf.setMinimumFractionDigits(0);
        nf.setMaximumFractionDigits(decimals);
        return nf.format(value);
    }
}
