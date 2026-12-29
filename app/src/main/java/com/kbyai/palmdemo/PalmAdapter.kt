package com.kbyai.palmdemo

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView

class PalmAdapter(context: Context, people: ArrayList<PalmPerson>) :
    ArrayAdapter<PalmPerson>(context, 0, people) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_person, parent, false)
        val person = getItem(position) ?: return view

        view.findViewById<TextView>(R.id.textName).text = person.name
        view.findViewById<ImageView>(R.id.imageFace).setImageBitmap(person.image)
        view.findViewById<ImageButton>(R.id.buttonDelete).setOnClickListener {
            PalmStore.remove(person)
            notifyDataSetChanged()
        }
        return view
    }
}
