<?xml version="1.0" encoding="utf-8"?>
<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#0D0D0F"
    android:fillViewport="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="14dp">

        <!-- Top Header -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#181611"
            android:orientation="vertical"
            android:padding="12dp">

            <TextView
                android:id="@+id/tvAppTitle"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:text="HIDAYAT NUMBER SEARCH"
                android:textColor="#F5C242"
                android:textSize="20sp"
                android:textStyle="bold" />

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <TextView
                    android:id="@+id/tvUserInfo"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:text="User ID: Loading..."
                    android:textColor="#E6DEC8"
                    android:textSize="13sp" />

                <TextView
                    android:id="@+id/tvTrialStatus"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="#2B2310"
                    android:paddingHorizontal="10dp"
                    android:paddingVertical="4dp"
                    android:text="7-Day Trial Active"
                    android:textColor="#F5C242"
                    android:textSize="12sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <Button
                android:id="@+id/btnSubscribe"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="8dp"
                android:backgroundTint="#2A2210"
                android:text="Contact for Subscription"
                android:textColor="#F5C242"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Profile & WhatsApp Lock -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:background="#161512"
            android:orientation="vertical"
            android:padding="10dp">

            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:orientation="horizontal">

                <EditText
                    android:id="@+id/etUserName"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="6dp"
                    android:layout_weight="1"
                    android:backgroundTint="#D4A024"
                    android:hint="Apna Naam"
                    android:inputType="textPersonName"
                    android:textColor="#FFFFFF"
                    android:textColorHint="#8A8270" />

                <EditText
                    android:id="@+id/etUserWhatsApp"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="6dp"
                    android:layout_weight="1"
                    android:backgroundTint="#D4A024"
                    android:hint="WhatsApp (03...)"
                    android:inputType="phone"
                    android:textColor="#FFFFFF"
                    android:textColorHint="#8A8270" />
            </LinearLayout>

            <Button
                android:id="@+id/btnSaveProfile"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="6dp"
                android:backgroundTint="#E2A926"
                android:text="Save Profile &amp; Lock WhatsApp"
                android:textColor="#111111"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Prefix Selector -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="UFONE PREFIX SELECTOR (0330 - 0337)"
            android:textColor="#F5C242"
            android:textSize="12sp"
            android:textStyle="bold" />

        <Spinner
            android:id="@+id/spPrefix"
            android:layout_width="match_parent"
            android:layout_height="44dp"
            android:layout_marginTop="6dp"
            android:background="#1D1B15" />

        <!-- Series Categories -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="SERIES CATEGORY"
            android:textColor="#F5C242"
            android:textSize="12sp"
            android:textStyle="bold" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnCat1"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="010101-989898"
                android:textColor="#F5C242"
                android:textSize="12sp" />

            <Button
                android:id="@+id/btnCat9"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="9 Series"
                android:textColor="#F5C242"
                android:textSize="12sp" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnCat2"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="0100101-9899898"
                android:textColor="#E6DEC8"
                android:textSize="11sp" />

            <Button
                android:id="@+id/btnCat3"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="0101001-9898998"
                android:textColor="#E6DEC8"
                android:textSize="11sp" />
        </LinearLayout>

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnCat4"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="1110101-9998989"
                android:textColor="#E6DEC8"
                android:textSize="11sp" />

            <Button
                android:id="@+id/btnCat5"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="4dp"
                android:layout_weight="1"
                android:backgroundTint="#1E1C16"
                android:text="0101222-9898999"
                android:textColor="#E6DEC8"
                android:textSize="11sp" />
        </LinearLayout>

        <!-- Manual Search 4-7 Digits -->
        <TextView
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:text="MANUAL SEARCH (4-7 DIGITS)"
            android:textColor="#F5C242"
            android:textSize="12sp"
            android:textStyle="bold" />

        <EditText
            android:id="@+id/etManualPattern"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:backgroundTint="#D4A024"
            android:hint="Enter 4 to 7 digits (e.g., 7860, 9999)..."
            android:inputType="number"
            android:maxLength="7"
            android:textColor="#FFFFFF"
            android:textColorHint="#8A8270" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="6dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnManualOnce"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginEnd="6dp"
                android:layout_weight="1"
                android:backgroundTint="#25221A"
                android:text="Check Once"
                android:textColor="#F5C242" />

            <Button
                android:id="@+id/btnManualStart"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="6dp"
                android:layout_weight="1"
                android:backgroundTint="#25221A"
                android:text="Start Manual"
                android:textColor="#F5C242" />
        </LinearLayout>

        <!-- START / STOP -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="12dp"
            android:orientation="horizontal">

            <Button
                android:id="@+id/btnStart"
                android:layout_width="0dp"
                android:layout_height="52dp"
                android:layout_marginEnd="6dp"
                android:layout_weight="1"
                android:backgroundTint="#E8B32C"
                android:text="START"
                android:textColor="#111111"
                android:textSize="15sp"
                android:textStyle="bold" />

            <Button
                android:id="@+id/btnStop"
                android:layout_width="0dp"
                android:layout_height="52dp"
                android:layout_marginStart="6dp"
                android:layout_weight="1"
                android:backgroundTint="#3B1717"
                android:text="STOP"
                android:textColor="#FF6B6B"
                android:textSize="15sp"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Live Ufone Website -->
        <Button
            android:id="@+id/btnLiveWeb"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:backgroundTint="#1E1B12"
            android:text="Open Live Ufone Website"
            android:textColor="#F5C242"
            android:textStyle="bold" />

        <!-- Status & Matched 11-Digit Numbers -->
        <TextView
            android:id="@+id/tvActiveSearch"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:text="Status: Idle | Running in Background"
            android:textColor="#C9B98A"
            android:textSize="13sp" />

        <TextView
            android:id="@+id/tvMatchedNumbers"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:background="#171510"
            android:padding="12dp"
            android:text="MATCHED 11-DIGIT NUMBERS\nNone yet"
            android:textColor="#F5C242"
            android:textIsSelectable="true"
            android:textSize="14sp" />

    </LinearLayout>
</ScrollView>
