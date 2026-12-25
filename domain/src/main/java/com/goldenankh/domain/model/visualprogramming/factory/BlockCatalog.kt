package com.goldenankh.domain.model.visualprogramming.factory

interface BlockCatalog {
    val userBlocks: List<BlockFactory>
    val initialOutput: BlockFactory
}