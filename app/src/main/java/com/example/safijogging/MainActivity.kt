package com.example.safijogging
import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity

import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

import pub.devrel.easypermissions.EasyPermissions
import pub.devrel.easypermissions.AppSettingsDialog
class MainActivity : AppCompatActivity(),
    EasyPermissions.PermissionCallbacks {
    private lateinit var tvSuivi: TextView
    private lateinit var tvPosition: TextView
    private lateinit var btnStartTracking: Button
    private var isBlocked = false
    companion object { const val RC_LOCATION = 100 }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvSuivi = findViewById(R.id.tvSuivi)
        tvPosition = findViewById(R.id.tvPosition)
        btnStartTracking = findViewById(R.id.btnStartTracking)
        btnStartTracking.setOnClickListener {
            if (isBlocked) { openSettings() }
            else { checkLocationPermission() }
        }
    }
    private fun checkLocationPermission() {
        if (EasyPermissions.hasPermissions(this, Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            startTracking() }
        else {
            EasyPermissions.requestPermissions(this,
                "SafiJogging a besoin de votre position pour suivre votre course.",
                RC_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }
    override fun onPermissionsGranted(requestCode: Int, perms: List<String>) {
        if (requestCode == RC_LOCATION &&
            EasyPermissions.hasPermissions(this, Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            isBlocked = false
            startTracking()
        }
    }
    override fun onPermissionsDenied(requestCode: Int, perms: List<String>) {
        if (requestCode == RC_LOCATION) {
            if (EasyPermissions.somePermissionPermanentlyDenied(this, perms)) {
                isBlocked = true
                tvSuivi.text = "Position bloquée"
                btnStartTracking.text = "Ouvrir les paramètres"
                tvPosition.text = "Permission bloquée" }
            else {
                tvSuivi.text = "Position refusée"
                btnStartTracking.text = "Réessayer"
                tvPosition.text = "Veuillez autoriser la localisation."
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show()
            }
        }
    }
    private fun openSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null))
        startActivity(intent)
    }
    override fun onResume() {
        super.onResume()
        if (isBlocked &&
            EasyPermissions.hasPermissions(this, Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            isBlocked = false
            startTracking()
        }
    }
    private fun startTracking() {
        tvSuivi.text = "Suivi activé ✅"
        btnStartTracking.text = "Actualiser ma position"
        showLocation()
    }
    @SuppressLint("MissingPermission")

    private fun showLocation() {
        LocationServices
            .getFusedLocationProviderClient(this)
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location == null) {
                    tvPosition.text = "Position introuvable" }
                else {
                    val safe = isInSafeZone(location.latitude, location.longitude)
                    val zone = if (safe) { "Zone sécurisée" }
                    else { "Hors zone" }

                    tvPosition.text = "%.4f, %.4f\n%s".format(location.latitude, location.longitude, zone)
                }
            }
            .addOnFailureListener { tvPosition.text = "Erreur de localisation" }
    }
}
