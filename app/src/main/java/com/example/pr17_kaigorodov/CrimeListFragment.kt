package com.example.pr17_kaigorodov

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.fragment.app.Fragment

class CrimeListFragment : Fragment() {

    private lateinit var crimeListView: ListView
    private lateinit var adapter: CrimeAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_crime_list, container, false)

        crimeListView = view.findViewById(R.id.crime_list)
        val emptyView = view.findViewById<TextView>(R.id.crime_list_empty)
        crimeListView.emptyView = emptyView

        adapter = CrimeAdapter()
        crimeListView.adapter = adapter
        crimeListView.setOnItemClickListener { _, _, position, _ ->
            openCrime(adapter.getItem(position))
        }

        view.findViewById<Button>(R.id.new_crime_button).setOnClickListener {
            openCrime(CrimeLab.addCrime())
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }

    private fun openCrime(crime: Crime) {
        parentFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, CrimeFragment.newInstance(crime.id))
            .addToBackStack(null)
            .commit()
    }

    private inner class CrimeAdapter : BaseAdapter() {

        private val crimes: List<Crime>
            get() = CrimeLab.crimes

        override fun getCount(): Int = crimes.size

        override fun getItem(position: Int): Crime = crimes[position]

        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(requireContext())
                .inflate(R.layout.item_crime, parent, false)

            val crime = getItem(position)

            view.findViewById<TextView>(R.id.item_crime_title).text =
                crime.title.ifBlank { getString(R.string.crime_untitled) }

            view.findViewById<TextView>(R.id.item_crime_date).text =
                DateFormat.format("EEE, MMM dd, yyyy HH:mm", crime.date)

            view.findViewById<TextView>(R.id.item_crime_suspect).text =
                if (crime.suspect.isBlank()) {
                    getString(R.string.crime_report_no_suspect)
                } else {
                    getString(R.string.crime_report_suspect, crime.suspect)
                }

            return view
        }
    }
}
