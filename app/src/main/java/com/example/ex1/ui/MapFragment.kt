package com.example.ex1.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ex1.R
import com.example.ex1.Score
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment() {

    private var googleMap: GoogleMap? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        val supportMapFragment = childFragmentManager.findFragmentById(R.id.google_map) as SupportMapFragment?
        supportMapFragment?.getMapAsync { map ->
            googleMap = map
        }
        return view
    }

    fun zoomToLocation(lat: Double, lon: Double) {
        val location = LatLng(lat, lon)
        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))
        googleMap?.addMarker(MarkerOptions().position(location).title("Score Location"))
    }

    fun zoomToAllMarkers(scores: ArrayList<Score>) {
        if (googleMap == null || scores.isEmpty()) return

        googleMap?.clear()

        for (score in scores) {
            googleMap?.addMarker(
                MarkerOptions()
                    .position(LatLng(score.lat, score.lon))
                    .title("${score.name}: ${score.score}")
                    .icon(getMarkerIconFromDrawable(R.drawable.location))
            )
        }

        val firstLocation = LatLng(scores[0].lat, scores[0].lon)
        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(firstLocation, 12f))
    }

    private fun getMarkerIconFromDrawable(id: Int): BitmapDescriptor? {
        val context = context ?: return null
        val vectorDrawable = ContextCompat.getDrawable(context, id) ?: return null
        vectorDrawable.setBounds(0, 0, vectorDrawable.intrinsicWidth, vectorDrawable.intrinsicHeight)
        val bitmap = Bitmap.createBitmap(
            vectorDrawable.intrinsicWidth,
            vectorDrawable.intrinsicHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        vectorDrawable.draw(canvas)
        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}