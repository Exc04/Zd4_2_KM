package com.example.pr17_kaigorodov

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import java.util.UUID

class CrimeFragment : Fragment() {

    private lateinit var crime: Crime
    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var categorySpinner: Spinner
    private lateinit var suspectButton: Button
    private lateinit var reportButton: Button
    private lateinit var suspectHint: TextView

    private val titleWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            crime.title = s?.toString().orEmpty()
        }

        override fun afterTextChanged(s: Editable?) = Unit
    }

    private val pickContact =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val contactUri: Uri? =
                if (result.resultCode == Activity.RESULT_OK) result.data?.data else null

            if (contactUri != null) {
                val suspect = queryContactName(contactUri)
                if (suspect.isNotBlank()) {
                    crime.suspect = suspect
                    updateSuspectButton()
                    openSuspectFragment()
                } else {
                    Toast.makeText(requireContext(), R.string.contact_read_error, Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val crimeId = UUID.fromString(requireArguments().getString(ARG_CRIME_ID))
        crime = CrimeLab.getCrime(crimeId) ?: Crime()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title)
        dateButton = view.findViewById(R.id.crime_date)
        solvedCheckBox = view.findViewById(R.id.crime_solved)
        categorySpinner = view.findViewById(R.id.crime_category)
        suspectButton = view.findViewById(R.id.crime_suspect)
        reportButton = view.findViewById(R.id.crime_report)
        suspectHint = view.findViewById(R.id.crime_suspect_hint)

        view.findViewById<Button>(R.id.crime_back_button).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        titleField.setText(crime.title)

        dateButton.apply {
            text = DateFormat.format(DATE_FORMAT, crime.date)
            isEnabled = false
        }

        solvedCheckBox.isChecked = crime.isSolved

        setupCategorySpinner()
        updateSuspectButton()
        setupSuspectButton()
        setupReportButton()

        return view
    }

    override fun onStart() {
        super.onStart()
        titleField.addTextChangedListener(titleWatcher)
        solvedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            crime.isSolved = isChecked
        }
    }

    override fun onStop() {
        super.onStop()
        titleField.removeTextChangedListener(titleWatcher)
    }

    private fun setupCategorySpinner() {
        val categories = resources.getStringArray(R.array.crime_categories)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        val selectedIndex = categories.indexOf(crime.category).coerceAtLeast(0)
        categorySpinner.setSelection(selectedIndex, false)

        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                crime.category = categories[position]
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupSuspectButton() {
        val pickContactIntent =
            Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)

        suspectButton.setOnClickListener {
            pickContact.launch(pickContactIntent)
        }

        val resolvedActivity = requireActivity().packageManager.resolveActivity(
            pickContactIntent,
            android.content.pm.PackageManager.MATCH_DEFAULT_ONLY
        )
        suspectButton.isEnabled = resolvedActivity != null
    }

    private fun setupReportButton() {
        reportButton.setOnClickListener {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.crime_report_subject))
            }
            startActivity(
                Intent.createChooser(sendIntent, getString(R.string.send_report))
            )
        }
    }

    private fun updateSuspectButton() {
        suspectButton.text = crime.suspect.ifBlank {
            getString(R.string.crime_suspect_text)
        }
        suspectHint.text = if (crime.suspect.isBlank()) {
            getString(R.string.crime_suspect_hint_empty)
        } else {
            getString(R.string.crime_suspect_hint)
        }
    }

    private fun openSuspectFragment() {
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, SuspectFragment.newInstance(crime.id))
            .addToBackStack(null)
            .commit()
    }

    private fun queryContactName(contactUri: Uri): String {
        val projection = arrayOf(ContactsContract.Contacts.DISPLAY_NAME)
        return try {
            requireActivity().contentResolver
                .query(contactUri, projection, null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else ""
                }
                .orEmpty()
        } catch (e: Exception) {
            ""
        }
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.isSolved) {
            getString(R.string.crime_report_solved)
        } else {
            getString(R.string.crime_report_unsolved)
        }

        val dateString = DateFormat.format(DATE_FORMAT, crime.date).toString()

        val suspect = if (crime.suspect.isBlank()) {
            getString(R.string.crime_report_no_suspect)
        } else {
            getString(R.string.crime_report_suspect, crime.suspect)
        }

        return getString(
            R.string.crime_report,
            crime.title.ifBlank { getString(R.string.crime_untitled) },
            dateString,
            solvedString,
            suspect
        )
    }

    companion object {
        private const val ARG_CRIME_ID = "crime_id"
        private const val DATE_FORMAT = "EEE, MMM dd, HH:mm:ss z yyyy"

        fun newInstance(crimeId: UUID): CrimeFragment {
            return CrimeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CRIME_ID, crimeId.toString())
                }
            }
        }
    }
}
