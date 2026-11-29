package br.edu.fornada.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.edu.fornada.domain.TextoBusca

class FornadaDbHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, Esquema.NOME_BANCO, null, Esquema.VERSAO) {

    init {
        // ALTA PERFORMANCE: com WAL, leituras não ficam bloqueadas durante uma escrita.
        setWriteAheadLoggingEnabled(true)
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    // onCreate já é executado pelo Android dentro de uma transação.
    override fun onCreate(db: SQLiteDatabase) {
        Esquema.CRIAR.forEach(db::execSQL)
        popularCatalogo(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Só existe a versão 1. Uma versão futura deve migrar com ALTER TABLE,
        // preservando o histórico de pedidos.
    }

    /** ALTA PERFORMANCE: o INSERT é compilado uma única vez e reutilizado. */
    private fun popularCatalogo(db: SQLiteDatabase) {
        db.compileStatement(
            "INSERT INTO produtos (nome, nome_busca, descricao, categoria, preco_centavos, emoji) " +
                "VALUES (?, ?, ?, ?, ?, ?)"
        ).use { insert ->
            CATALOGO_INICIAL.forEach { p ->
                insert.clearBindings()
                insert.bindString(1, p.nome)
                insert.bindString(2, TextoBusca.normalizar(p.nome))
                insert.bindString(3, p.descricao)
                insert.bindString(4, p.categoria.name)
                insert.bindLong(5, p.precoCentavos)
                insert.bindString(6, p.emoji)
                insert.executeInsert()
            }
        }
    }
}

/** Executa o bloco em transação: ou tudo é gravado, ou nada é. */
inline fun <T> SQLiteDatabase.emTransacao(bloco: SQLiteDatabase.() -> T): T {
    beginTransaction()
    try {
        val resultado = bloco()
        setTransactionSuccessful()
        return resultado
    } finally {
        endTransaction()
    }
}
