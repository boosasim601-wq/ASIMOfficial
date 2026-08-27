package com.asimofficial.gameutility.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.asimofficial.gameutility.databinding.ItemGameBinding
import com.asimofficial.gameutility.model.GameApp

class GameAdapter(
    private val onGameClicked: (GameApp) -> Unit
) : ListAdapter<GameApp, GameAdapter.GameViewHolder>(
    DIFF_CALLBACK
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): GameViewHolder {

        val binding =
            ItemGameBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        return GameViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: GameViewHolder,
        position: Int
    ) {
        holder.bind(getItem(position))
    }

    inner class GameViewHolder(
        private val binding: ItemGameBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    ) {

        fun bind(game: GameApp) {

            binding.gameName.text =
                game.appName

            binding.packageName.text =
                game.packageName

            binding.gameIcon.setImageDrawable(
                game.icon
            )

            binding.root.setOnClickListener {
                onGameClicked(game)
            }
        }
    }

    companion object {

        private val DIFF_CALLBACK =
            object :
                DiffUtil.ItemCallback<GameApp>() {

                override fun areItemsTheSame(
                    oldItem: GameApp,
                    newItem: GameApp
                ): Boolean {

                    return oldItem.packageName ==
                        newItem.packageName
                }

                override fun areContentsTheSame(
                    oldItem: GameApp,
                    newItem: GameApp
                ): Boolean {

                    return oldItem ==
                        newItem
                }
            }
    }
}