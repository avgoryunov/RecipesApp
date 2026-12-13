package ru.avgoryunov.recipesapp

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import ru.avgoryunov.recipesapp.RecipeFragment.Companion.ARG_RECIPE
import ru.avgoryunov.recipesapp.databinding.FragmentListRecipesBinding

class RecipesListFragment : Fragment() {
    private var _binding: FragmentListRecipesBinding? = null
    private val binding
        get() = _binding
            ?: throw IllegalStateException("Binding for FragmentListRecipesBinding must not be null")

    private var categoryId: Int? = null
    private var categoryName: String? = null
    private var categoryImageUrl: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let { args ->
            categoryId = args.getInt(CategoriesListFragment.ARG_CATEGORY_ID)
            categoryName = args.getString(CategoriesListFragment.ARG_CATEGORY_NAME)
            categoryImageUrl = args.getString(CategoriesListFragment.ARG_CATEGORY_IMAGE_URL)
        }

        initUI()
        initRecycler()
    }

    private fun initUI() {
        binding.tvCategoryTitle.text = categoryName

        val drawable = try {
            categoryImageUrl?.let { imageUrl ->
                requireContext().assets.open(imageUrl)
                    .use { stream -> Drawable.createFromStream(stream, null) }
            }
        } catch (e: Exception) {
            Log.e("!!!", "Ошибка загрузки изображения категории", e)
            null
        }
        binding.ivCategoryImage.setImageDrawable(drawable)
    }

    private fun initRecycler() {
        val recipes = categoryId?.let { STUB.getRecipesByCategoryId(0) } ?: emptyList()
        val recipesAdapter = RecipesListAdapter(recipes)
        binding.rvRecipe.adapter = recipesAdapter
        recipesAdapter.setOnItemClickListener(object :
            RecipesListAdapter.OnItemClickListener {
            override fun onItemClick(recipeId: Int) {
                openRecipesByRecipeId(recipeId)
            }
        })
    }

    private fun openRecipesByRecipeId(recipeId: Int) {
        val recipe = STUB.getRecipeById(recipeId)
        val bundle = bundleOf(ARG_RECIPE to recipe)

        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace<RecipeFragment>(R.id.mainContainer, args = bundle)
            addToBackStack(null)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}