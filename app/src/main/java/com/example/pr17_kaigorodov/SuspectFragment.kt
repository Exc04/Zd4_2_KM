package com.example.pr17_kaigorodov

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.UUID

/**
 * Информация о выбранном подозреваемом выводится на отдельном фрагменте.
 * Данные берутся из Crime, которая уже сохранена в CrimeLab, поэтому
 * после возврата к списку имя подозреваемого остается в записи.
 */
class SuspectFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_suspect, container, false)

        val crimeId = UUID.fromString(requireArguments().getString(ARG_CRIME_ID))
        val crime = CrimeLab.getCrime(crimeId)

        view.findViewById<Button>(R.id.suspect_back_button).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        if (crime == null) {
            return view
        }

        view.findViewById<TextView>(R.id.suspect_name).text =
            crime.suspect.ifBlank { getString(R.string.suspect_no_name) }

        view.findViewById<TextView>(R.id.suspect_crime_title).text =
            crime.title.ifBlank { getString(R.string.crime_untitled) }

        view.findViewById<TextView>(R.id.suspect_category).text = crime.category

        view.findViewById<TextView>(R.id.suspect_date).text =
            DateFormat.format(DATE_FORMAT, crime.date)

        view.findViewById<TextView>(R.id.suspect_status).text =
            if (crime.isSolved) {
                getString(R.string.status_solved)
            } else {
                getString(R.string.status_unsolved)
            }

        return view
    }

    companion object {
        private const val ARG_CRIME_ID = "crime_id"
        private const val DATE_FORMAT = "EEE, MMM dd, yyyy HH:mm"

        fun newInstance(crimeId: UUID): SuspectFragment {
            return SuspectFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CRIME_ID, crimeId.toString())
                }
            }
        }
    }
}
