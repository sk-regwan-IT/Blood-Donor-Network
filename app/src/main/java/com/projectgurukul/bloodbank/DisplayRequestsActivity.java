
package com.projectgurukul.bloodbank;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;

import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.projectgurukul.bloodbank.adapters.UserAdapter;
import com.projectgurukul.bloodbank.model.User;

import java.util.ArrayList;
import java.util.HashMap;

// Creating a class for DisplayRequestsActivity
public class DisplayRequestsActivity extends AppCompatActivity {

    // Declaring all the required variables
    RecyclerView list;
    ArrayList<User>requests,temp;
    UserAdapter adapter;
    EditText districtFilter;
    User self;
    String uid = FirebaseAuth.getInstance().getUid();
    PopupMenu popupMenu;
    AppCompatButton requestCancelBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_requests);

        // Initializing all the variables
        initializeComponents();

        // Setting the adapter for the list of requests
        getRequests();


    }

    // This method updates the list of requests based on the district
    private void updateList(String toString) {
        temp.clear();
        for( User v : requests){
            if(v.getDistrict().toUpperCase().contains(toString)||toString.equalsIgnoreCase("ALL")) {
                temp.add(v);
            }
        }
        adapter.updateList(temp);
    }

    // This method initializes pop up menu items and sets the adapter for the list of requests
    private void initializeComponents() {
        requestCancelBtn = findViewById(R.id.btnAddRequest);
        popupMenu = new PopupMenu(this,findViewById(R.id.more));
        popupMenu.getMenuInflater().inflate(R.menu.context_menu,popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {

            // If the user clicks on the change password option, then the password reset link is sent to the registered email
            if(item.getItemId() == R.id.changePass){
                FirebaseAuth.getInstance().sendPasswordResetEmail(self.getEmail());
                Snackbar snack = Snackbar.make(findViewById(android.R.id.content),"Password Reset Link Sent On Registered Email.", Snackbar.LENGTH_LONG);
                View view1 = snack.getView();
                FrameLayout.LayoutParams params =(FrameLayout.LayoutParams)view1.getLayoutParams();
                params.gravity = Gravity.CENTER_VERTICAL;
                view1.setLayoutParams(params);
                snack.show();

            // If the user clicks on the logout option, then the user is logged out and the splash screen is displayed
            }else if(item.getItemId() == R.id.logout){
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(this,SplashScreen.class));
                DisplayRequestsActivity.this.finish();
            }
            return true;
        });

        temp = new ArrayList<>();
        requests = new ArrayList<>();
        districtFilter = findViewById(R.id.districtFilterRequest);
        list = findViewById(R.id.requestList);
        requests = new ArrayList<>();
        adapter = new UserAdapter(this, requests, position -> {
            //call button handle
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:"+temp.get(position).getMobile()));
            startActivity(intent);
        }, position -> {
            //share button handle
            User sent = temp.get(position);
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "*Urgent*\n"+ sent.getFName()+" requires "+sent.getBloodGroup()+" blood urgently.\nPlease contact "+sent.getFName()+" at "+sent.getMobile()+" for further details.\n\nHis/Her Contact details are:\nName: *"+sent.getFName()+" "+sent.getLName()+"*\nPhone Number: *"+sent.getMobile()+"*\nCity/Town/Village: *"+sent.getTown()+"*\nPinCode: *"+sent.getPincode()+"*\nDistrict: *"+sent.getDistrict()+"*\nState: *"+sent.getState()+"*\n\n*Please share this message with your friends and family.*");
            sendIntent.setType("text/plain");
            Intent shareIntent = Intent.createChooser(sendIntent, null);
            startActivity(shareIntent);
        });


        list.setLayoutManager(new LinearLayoutManager(DisplayRequestsActivity.this));
        list.setAdapter(adapter);
        districtFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                updateList(s.toString());
            }
        });
    }

    // If the user clicks on the View Donors button, then the list of donors is displayed
    public void viewDonorsList(View view) {
        startActivity(new Intent(DisplayRequestsActivity.this,DisplayDonorsActivity.class));
        this.finish();
    }

    // If the user clicks on the 3 dots, then the pop up menu is displayed
    public void popUp(View view) {
        popupMenu.show();
    }

    // Retrieving the list of requests from the database
    private void getRequests() {

        // Retrieving the list of requests from the database
        FirebaseDatabase.getInstance().getReference("Donors").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                requests.clear();
                temp.clear();
                for(DataSnapshot ds:snapshot.getChildren()){
                    User user = ds.getValue(User.class);

                    // If the user is a donor and has requested for blood, then the user is added to the list of requests
                    if(user.getStep().equals("Done")) {
                        if (user.getRequestBlood().equals("True")) {
                            requests.add(user);
                            temp.add(user);
                        }
                        if (user.getUID().equals(uid)) {
                            self = user;
                            if (self.getRequestBlood().equals("True")) {
                                requestCancelBtn.setText("Cancel Blood Request");
                            } else {
                                requestCancelBtn.setText("Request Blood");
                            }
                        }
                    }
                }

                // Updating the list of requests based on the district
                updateList(districtFilter.getText().toString());
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    // If the user clicks on the Request Blood button, then the user is added to the list of requests
    public void requestBlood(View view) {
        if(self.getRequestBlood().equals("True")){
            updateBloodRequest(false);
        }else {
            updateBloodRequest(true);
        }
    }

    // This method updates the request blood status of the user
    private void updateBloodRequest(boolean b) {
        HashMap<String,Object> hashMap = new HashMap<>();
        if(b){
            hashMap.put("RequestBlood","True");
        }else {
            hashMap.put("RequestBlood","False");
        }
        FirebaseDatabase.getInstance().getReference("Donors").child(uid).updateChildren(hashMap);
    }
}