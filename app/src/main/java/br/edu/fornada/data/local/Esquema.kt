package br.edu.fornada.data.local

/** DDL do banco. Fica separado do helper para ser lido (e explicado) de uma vez. */
object Esquema {
    const val NOME_BANCO = "fornada.db"
    const val VERSAO = 1

    val CRIAR = listOf(
        """
        CREATE TABLE produtos (
            id             INTEGER PRIMARY KEY AUTOINCREMENT,
            nome           TEXT    NOT NULL UNIQUE,
            nome_busca     TEXT    NOT NULL,
            descricao      TEXT    NOT NULL,
            categoria      TEXT    NOT NULL,
            preco_centavos INTEGER NOT NULL CHECK (preco_centavos > 0),
            emoji          TEXT    NOT NULL,
            favorito       INTEGER NOT NULL DEFAULT 0 CHECK (favorito IN (0, 1))
        )
        """,
        """
        CREATE TABLE carrinho_itens (
            produto_id INTEGER PRIMARY KEY REFERENCES produtos(id) ON DELETE CASCADE,
            quantidade INTEGER NOT NULL CHECK (quantidade BETWEEN 1 AND 20)
        )
        """,
        """
        CREATE TABLE pedidos (
            id                     INTEGER PRIMARY KEY AUTOINCREMENT,
            criado_em              INTEGER NOT NULL,
            status                 TEXT    NOT NULL,
            nome_cliente           TEXT    NOT NULL,
            telefone               TEXT    NOT NULL,
            endereco               TEXT    NOT NULL,
            pagamento              TEXT    NOT NULL,
            taxa_entrega_centavos  INTEGER NOT NULL CHECK (taxa_entrega_centavos >= 0),
            total_centavos         INTEGER NOT NULL CHECK (total_centavos > 0)
        )
        """,
        // Nome e preço são copiados: o histórico não muda se o catálogo mudar.
        """
        CREATE TABLE pedido_itens (
            id             INTEGER PRIMARY KEY AUTOINCREMENT,
            pedido_id      INTEGER NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
            nome           TEXT    NOT NULL,
            preco_centavos INTEGER NOT NULL,
            quantidade     INTEGER NOT NULL CHECK (quantidade > 0)
        )
        """,
        "CREATE INDEX idx_produtos_categoria ON produtos(categoria)",
        "CREATE INDEX idx_pedido_itens_pedido ON pedido_itens(pedido_id)"
    )
}
