package com.example.masterapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Signup_activity extends AppCompatActivity {

    TextView login_signup;

    EditText name, email_signup, number_signup, password_signup, confirm_password_signup;

    Button signup_button;
    SQLiteDatabase db; // room database
    ProgressDialog pd;

    ApiInterface apiInterface;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        db = openOrCreateDatabase("masterapp.db", MODE_PRIVATE, null);
        String userTable = "CREATE TABLE IF NOT EXISTS user(userid INTEGER PRIMARY KEY AUTOINCREMENT, name VARCHAR(50), email VARCHAR(30), contact VARCHAR(10), password VARCHAR(20))";
        db.execSQL(userTable);

        name = findViewById(R.id.name_signup);
        email_signup = findViewById(R.id.email_signup);
        number_signup = findViewById(R.id.number_signup);
        password_signup = findViewById(R.id.password_signup);
        confirm_password_signup = findViewById(R.id.confirm_password_signup);
        login_signup = findViewById(R.id.login_signup);
        signup_button = findViewById(R.id.signup_button);

        signup_button.setOnClickListener(view -> {
            String name_text = name.getText().toString();
            String email_text = email_signup.getText().toString();
            String number_text = number_signup.getText().toString();
            String password_text = password_signup.getText().toString();
            String confirm_password_text = confirm_password_signup.getText().toString();

            if (name_text.isEmpty()){
                name.setError("Enter Name");
                name.requestFocus();
                return;
            }
            if (email_text.isEmpty()){
                email_signup.setError("Enter Email");
                email_signup.requestFocus();
                return;
            }
            if(!Patterns.EMAIL_ADDRESS.matcher(email_text).matches()){
                email_signup.setError("Enter Valid Email");
                email_signup.requestFocus();
                return;
            }

            if (number_text.isEmpty()){
                number_signup.setError("Enter Number");
                number_signup.requestFocus();
                return;
            }
            if (number_text.length() !=10){
                number_signup.setError("Contact number must be 10 digits");
                number_signup.requestFocus();
                return;
            }
            if (password_text.isEmpty()){
                password_signup.setError("Enter Password");
                password_signup.requestFocus();
                return;
            }
            if (password_text.length() < 6){
                password_signup.setError("Password must be 6 characters long");
                password_signup.requestFocus();
                return;
            }
            if (confirm_password_text.isEmpty()){
                confirm_password_signup.setError("Enter Confirm Password");
                confirm_password_signup.requestFocus();
                return;
            }
            if (!confirm_password_text.equals(password_text)){
                confirm_password_signup.setError("Password does not match");
                confirm_password_signup.requestFocus();
                return;
            }

            else{
//                String checkUser = "SELECT * FROM user WHERE email = '"+email_text+"' OR contact = '"+number_text+"'";
//                Cursor cursor = db.rawQuery(checkUser, null);
//                // cursor > 0 -> user exists, 0 -> user not exists
//
//                if(cursor.getCount()>0){
//                    Toast.makeText(this, "User Already Exists!", Toast.LENGTH_LONG).show();
//                    Intent intent = new Intent(Signup_activity.this, MainActivity.class);
//                    startActivity(intent);
//                }
//                else{
//                    String insertUser = "INSERT INTO user VALUES(NULL, '"+name_text+"', '"+email_text+"', '"+number_text+"', '"+password_text+"')";
//                    db.execSQL(insertUser);
//
//                    Toast.makeText(this, "User Added Successfully!", Toast.LENGTH_LONG).show();
//
//                    Intent intent = new Intent (Signup_activity.this, DashboardActivity.class);
//                    startActivity(intent);
//                }

                if(new ConnectionDetector(Signup_activity.this).isConnectingToInternet()){
                    pd = new ProgressDialog(Signup_activity.this);
                    pd.setMessage("Please Wait...");
                    pd.setCancelable(false);
                    pd.show();
                    doSignupRetrofit();
                }
                else{
                    new ConnectionDetector(Signup_activity.this).connectiondetect();
                }
            }

        });

        login_signup.setOnClickListener(view -> {
            Snackbar.make(view, "Welcome back", Snackbar.LENGTH_SHORT).setAction("Next", v -> {
                            Intent intent = new Intent(Signup_activity.this, MainActivity.class);
                            startActivity(intent);
            }).show();
            onBackPressed();
        });

    }

    private void doSignupRetrofit() {
        Call<GetSignupData> call = apiInterface.getSignupData(
                name.getText().toString(),
                email_signup.getText().toString(),
                number_signup.getText().toString(),
                password_signup.getText().toString()
        );

        call.enqueue(new Callback<GetSignupData>() {
            @Override
            public void onResponse(Call<GetSignupData> call, Response<GetSignupData> response) {
                pd.dismiss();
                if(response.code() == 200){
                    if(response.body().status){
                        new CommonMethod(Signup_activity.this,response.body().message);
                        onBackPressed();
                    }
                    else{
                        new CommonMethod(Signup_activity.this,response.body().message);
                    }
                }
                else{
                    new CommonMethod(Signup_activity.this,"Server Error Code : "+response.code());
                }
            }

            @Override
            public void onFailure(Call<GetSignupData> call, Throwable t) {
                pd.dismiss();
                new CommonMethod(Signup_activity.this,t.getMessage());
                Log.d("RESPONSE",t.getMessage());
            }
        });

    }
}



