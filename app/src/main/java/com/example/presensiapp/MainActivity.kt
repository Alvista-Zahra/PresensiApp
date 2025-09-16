package com.example.countryapp

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import com.example.countryapp.databinding.ActivityMainBinding
import com.example.countryapp.databinding.DialogExitBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var kehadiran: Array<String>

    // Variabel untuk menyimpan hasil pilihan
    private var selectedDate: String = ""
    private var selectedTime: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        kehadiran = resources.getStringArray(R.array.kehadiran)

        with(binding) {
            val adapterKehadiran = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_item,
                kehadiran
            )
            adapterKehadiran.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerKehadiran.adapter = adapterKehadiran
            spinnerKehadiran.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (kehadiran[position].equals("Sakit", true)) {
                        etKeterangan.visibility = View.VISIBLE
                    } else {
                        etKeterangan.visibility = View.GONE
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

            // DatePicker
            binding.datePicker.init(
                binding.datePicker.year,
                binding.datePicker.month,
                binding.datePicker.dayOfMonth
            ) { _, year, month, day ->

                val datePickerDialog = DatePickerDialog(
                    this@MainActivity,
                    { _, y, m, d ->
                        val cal = Calendar.getInstance()
                        cal.set(y, m, d)
                        val format = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                        selectedDate = format.format(cal.time)

                        Toast.makeText(
                            this@MainActivity,
                            "Tanggal dipilih: $selectedDate",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    year,
                    month,
                    day
                )
                datePickerDialog.setOnCancelListener {
                }

                datePickerDialog.show()
            }

            // TimePicker
            timePicker.setOnTimeChangedListener { _, hourOfDay, minute ->
                val jamCalendar = Calendar.getInstance()
                jamCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                jamCalendar.set(Calendar.MINUTE, minute)

                val format = SimpleDateFormat("hh:mm a", Locale("en", "US"))
                selectedTime = format.format(jamCalendar.time)
                Toast.makeText(
                    this@MainActivity,
                    "Jam absensi: $selectedTime",
                    Toast.LENGTH_SHORT
                ).show()
            }


            // Tombol Submit
            btnSubmit.setOnClickListener {
                val hadir = spinnerKehadiran.selectedItem.toString()
                val keterangan =
                    if (etKeterangan.visibility == View.VISIBLE) etKeterangan.text.toString() else "-"

                Toast.makeText(
                    this@MainActivity,
                    "Presensi berhasil " +
                            "$selectedDate " +
                            "Jam: $selectedTime ",
                    Toast.LENGTH_LONG
                ).show()
            }

            // Tombol Exit
            btnExit.setOnClickListener {
                val dialog = DialogExit()
                dialog.show(supportFragmentManager, "dialogExit")
            }
        }
    }
}
class DialogExit : DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireActivity())
        val inflater = requireActivity().layoutInflater
        val binding = DialogExitBinding.inflate(inflater)
        with(binding) {
            btnYes.setOnClickListener {
                requireActivity().finish()
            }
            btnNo.setOnClickListener {
                dismiss()
            }
        }
        builder.setView(binding.root)
        return builder.create()
    }
}