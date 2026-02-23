package com.worapol.myinventory;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditActivity extends AppCompatActivity {

    private EditText etName, etPrice, etQuantity;
    private DatabaseHelper dbHelper;
    private int productId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        dbHelper = new DatabaseHelper(this);
        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        etQuantity = findViewById(R.id.etQuantity);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        // Check if editing
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("product_id")) {
            isEditMode = true;
            productId = extras.getInt("product_id");
            etName.setText(extras.getString("product_name"));
            etPrice.setText(String.valueOf(extras.getDouble("product_price")));
            etQuantity.setText(String.valueOf(extras.getInt("product_quantity")));
            setTitle("แก้ไขสินค้า");
        } else {
            setTitle("เพิ่มสินค้าใหม่");
        }

        btnSave.setOnClickListener(v -> saveProduct());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("กรุณากรอกชื่อสินค้า");
            etName.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            etPrice.setError("กรุณากรอกราคา");
            etPrice.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(quantityStr)) {
            etQuantity.setError("กรุณากรอกจำนวน");
            etQuantity.requestFocus();
            return;
        }

        double price = Double.parseDouble(priceStr);
        int quantity = Integer.parseInt(quantityStr);

        if (price < 0) {
            etPrice.setError("ราคาต้องไม่ติดลบ");
            return;
        }
        if (quantity < 0) {
            etQuantity.setError("จำนวนต้องไม่ติดลบ");
            return;
        }

        if (isEditMode) {
            Product product = new Product(productId, name, price, quantity);
            int rows = dbHelper.updateProduct(product);
            if (rows > 0) {
                Toast.makeText(this, "อัปเดตข้อมูลสำเร็จ", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "เกิดข้อผิดพลาด", Toast.LENGTH_SHORT).show();
            }
        } else {
            Product product = new Product(name, price, quantity);
            long id = dbHelper.addProduct(product);
            if (id > 0) {
                Toast.makeText(this, "เพิ่มสินค้าสำเร็จ", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "เกิดข้อผิดพลาด", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
