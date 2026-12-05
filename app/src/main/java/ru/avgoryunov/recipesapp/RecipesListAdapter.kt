package ru.avgoryunov.recipesapp

import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ru.avgoryunov.recipesapp.databinding.ItemRecipeBinding

class RecipesListAdapter(private val dataSet: List<Recipe>) :
    RecyclerView.Adapter<RecipesListAdapter.ViewHolder>() {

    private var itemClickListener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClick(recipeId: Int)
    }

    fun setOnItemClickListener(listener: OnItemClickListener) {
        itemClickListener = listener
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemRecipeBinding.bind(itemView)
        val imageView: ImageView = binding.ivRecipeImage
        val titleTextView: TextView = binding.tvRecipeTitle
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recipe, parent, false)
        return ViewHolder(itemView)
    }

    override fun onBindViewHolder(
        viewHolder: ViewHolder,
        position: Int
    ) {
        val recipe = dataSet[position]
        viewHolder.titleTextView.text = recipe.title

        val drawable = try {
            viewHolder.itemView.context.assets.open(recipe.imageUrl)
                .use { stream -> Drawable.createFromStream(stream, null) }
        } catch (e: Exception) {
            Log.e("!!!", "Ошибка загрузки изображения: ${recipe.imageUrl}", e)
            null
        }
        viewHolder.imageView.setImageDrawable(drawable)
        viewHolder.itemView.setOnClickListener { itemClickListener?.onItemClick(recipe.id) }
    }

    override fun getItemCount() = dataSet.size
}