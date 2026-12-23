package com.example.safijogging

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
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
    companion object {
        const val RC_LOCATION = 100
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvSuivi = findViewById(R.id.tvSuivi)
        tvPosition = findViewById(R.id.tvPosition)
        btnStartTracking = findViewById(R.id.btnStartTracking)
        btnStartTracking.setOnClickListener {
            checkLocationPermission()
        }
    }
    private fun checkLocationPermission() { // Vérifier la permission
        if (EasyPermissions.hasPermissions(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            startTracking()

        } else {
            EasyPermissions.requestPermissions(
                this,
                "SafiJogging a besoin de votre position pour suivre votre course.",
                RC_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }
    // Transmettre la réponse à EasyPermissions
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        EasyPermissions.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults,
            this
        )
    }

    // Permission accordée
    override fun onPermissionsGranted(
        requestCode: Int,
        perms: List<String>
    ) {

        if (requestCode == RC_LOCATION) {
            startTracking()
        }
    }

    // Permission refusée
    override fun onPermissionsDenied(
        requestCode: Int,
        perms: List<String>
    ) {

        if (requestCode == RC_LOCATION) {

            if (EasyPermissions.somePermissionPermanentlyDenied(
                    this,
                    perms
                )
            ) {

                AppSettingsDialog.Builder(this)
                    .build()
                    .show()

            } else {

                Toast.makeText(
                    this,
                    "Permission refusée. Impossible d'activer le suivi.",
                    Toast.LENGTH_LONG
                ).show()
            }

            btnStartTracking.isEnabled = false

            tvSuivi.text = "Suivi désactivé"

            tvPosition.text = "Position indisponible"
        }
    }

    // Activer le suivi
    private fun startTracking() {

        btnStartTracking.isEnabled = true

        tvSuivi.text = "Suivi activé ✅"

        showLocation()
    }

    // Afficher la position
    @SuppressLint("MissingPermission")
    private fun showLocation() {

        LocationServices
            .getFusedLocationProviderClient(this)
            .getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            )
            .addOnSuccessListener { location ->

                if (location == null) {

                    tvPosition.text = "Position introuvable"

                } else {

                    tvPosition.text =
                        "Latitude : %.4f\nLongitude : %.4f".format(
                            location.latitude,
                            location.longitude
                        )
                }
            }
    }
}