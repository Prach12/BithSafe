package BithSafe.git.utils

import java.security.MessageDigest

data class Block(
    val previousHash: String,
    val data: String,
    val hash: String
)

object BlockchainUtils {

    private val blockchain = mutableListOf<Block>()
    private val genesisBlock = Block("0", "Genesis Block", "0".sha256())

    init {
        blockchain.add(genesisBlock)
    }

    fun addBlock(data: String): Block {
        val previousBlock = blockchain.last()
        val newBlock = Block(
            previousBlock.hash,
            data,
            (previousBlock.hash + data).sha256()
        )
        blockchain.add(newBlock)
        return newBlock
    }

    fun isValid(): Boolean {
        for (i in 1 until blockchain.size) {
            val currentBlock = blockchain[i]
            val previousBlock = blockchain[i - 1]

            if (currentBlock.hash != (previousBlock.hash + currentBlock.data).sha256()) {
                return false
            }
        }
        return true
    }

    private fun String.sha256(): String {
        return MessageDigest
            .getInstance("SHA-256")
            .digest(this.toByteArray())
            .fold("") { str, it -> str + "%02x".format(it) }
    }
}
