package com.yourpackage.converter; // Change this to your actual package name

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private EditText editValue;
    private Spinner categorySpinner, fromUnitSpinner, toUnitSpinner;
    private TextView txtResult;
    private ListView historyListView;
    private ArrayList<String> historyList;
    private ArrayAdapter<String> historyAdapter;

    // Data for dynamic units
    private final String[] categories = {"📏 Length", "⚖️ Weight", "🌡️ Temperature", "💵 Currency"};
    private final HashMap<String, String[]> unitMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Views
        editValue = findViewById(R.id.editValue);
        categorySpinner = findViewById(R.id.categorySpinner);
        fromUnitSpinner = findViewById(R.id.fromUnitSpinner);
        toUnitSpinner = findViewById(R.id.toUnitSpinner);
        txtResult = findViewById(R.id.txtResult);
        historyListView = findViewById(R.id.historyListView);
        Button btnConvert = findViewById(R.id.btnConvert);

        // Define Units
        unitMap.put(categories[0], new String[]{"Kilometer", "Meter", "Centimeter", "Millimeter", "Mile", "Yard", "Foot", "Inch"});
        unitMap.put(categories[1], new String[]{"Kilogram", "Gram", "Milligram", "Pound", "Ounce"});
        unitMap.put(categories[2], new String[]{"Celsius", "Fahrenheit", "Kelvin"});
        unitMap.put(categories[3], new String[]{"USD", "EUR", "GBP", "INR", "JPY", "CAD"});

        // Setup Category Spinner
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        categorySpinner.setAdapter(catAdapter);

        // Dynamic Unit Update logic
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUnitSpinners(categories[position]);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Setup History
        historyList = new ArrayList<>();
        historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyList);
        historyListView.setAdapter(historyAdapter);

        btnConvert.setOnClickListener(v -> performConversion());
    }

    private void updateUnitSpinners(String category) {
        String[] units = unitMap.get(category);
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, units);
        fromUnitSpinner.setAdapter(unitAdapter);
        toUnitSpinner.setAdapter(unitAdapter);
    }

    private void performConversion() {
        String inputStr = editValue.getText().toString();
        if (inputStr.isEmpty()) {
            editValue.setError("Enter value");
            return;
        }

        double val = Double.parseDouble(inputStr);
        String category = categorySpinner.getSelectedItem().toString();
        String fromUnit = fromUnitSpinner.getSelectedItem().toString();
        String toUnit = toUnitSpinner.getSelectedItem().toString();
        double result = 0;

        // Conversion Logic using Base Unit approach
        if (category.contains("Length")) result = convertLength(val, fromUnit, toUnit);
        else if (category.contains("Weight")) result = convertWeight(val, fromUnit, toUnit);
        else if (category.contains("Temperature")) result = convertTemp(val, fromUnit, toUnit);
        else if (category.contains("Currency")) result = convertCurrency(val, fromUnit, toUnit);

        String finalResult = String.format("%.2f %s", result, toUnit);
        txtResult.setText(finalResult);

        // Update History
        String log = String.format("%s %s ➔ %s", inputStr, fromUnit, finalResult);
        historyList.add(0, log);
        historyAdapter.notifyDataSetChanged();
    }

    private double convertLength(double val, String from, String to) {
        HashMap<String, Double> toMeter = new HashMap<>();
        toMeter.put("Kilometer", 1000.0); toMeter.put("Meter", 1.0);
        toMeter.put("Centimeter", 0.01); toMeter.put("Millimeter", 0.001);
        toMeter.put("Mile", 1609.34); toMeter.put("Yard", 0.9144);
        toMeter.put("Foot", 0.3048); toMeter.put("Inch", 0.0254);
        return (val * toMeter.get(from)) / toMeter.get(to);
    }

    private double convertWeight(double val, String from, String to) {
        HashMap<String, Double> toGram = new HashMap<>();
        toGram.put("Kilogram", 1000.0); toGram.put("Gram", 1.0);
        toGram.put("Milligram", 0.001); toGram.put("Pound", 453.592);
        toGram.put("Ounce", 28.3495);
        return (val * toGram.get(from)) / toGram.get(to);
    }

    private double convertTemp(double val, String from, String to) {
        double celsius = (from.equals("Celsius")) ? val : (from.equals("Fahrenheit") ? (val - 32) * 5/9 : val - 273.15);
        return (to.equals("Celsius")) ? celsius : (to.equals("Fahrenheit") ? (celsius * 9/5) + 32 : celsius + 273.15);
    }

    private double convertCurrency(double val, String from, String to) {
        HashMap<String, Double> toUsd = new HashMap<>(); // Static rates for demonstration
        toUsd.put("USD", 1.0); toUsd.put("EUR", 0.92); toUsd.put("GBP", 0.79);
        toUsd.put("INR", 83.0); toUsd.put("JPY", 150.0); toUsd.put("CAD", 1.35);
        return (val / toUsd.get(from)) * toUsd.get(to);
    }
}