package eu.neclab.ngsildbroker.commons.datatypes.terms;

import com.github.jsonldjava.core.Context;
import eu.neclab.ngsildbroker.commons.constants.NGSIConstants;
import eu.neclab.ngsildbroker.commons.exceptions.ResponseException;
import eu.neclab.ngsildbroker.commons.tools.QueryParser;
import io.vertx.mutiny.sqlclient.Tuple;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class QQueryTermNotExistenceTest {

    @Test
    public void testNotExistenceParsesAttribute() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("!temperature", null);
        assertEquals("temperature", term.getAttribute());
        assertEquals(NGSIConstants.QUERY_NOT, term.getOperator());
        assertTrue(term.getOperant() == null || term.getOperant().isEmpty());
    }

    @Test
    public void testNotExistenceSubAttributeParsesAttribute() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("!relatedParty.datasetId", null);
        assertEquals("relatedParty.datasetId", term.getAttribute());
        assertEquals(NGSIConstants.QUERY_NOT, term.getOperator());
        assertTrue(term.getOperant() == null || term.getOperant().isEmpty());
    }

    @Test
    public void testNotExistenceInAndQuery() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("temperature==20;!humidity", new Context());
        assertEquals("temperature", term.getAttribute());
        assertTrue(term.isNextAnd());
        QQueryTerm next = term.getNext();
        assertNotNull(next);
        assertEquals("humidity", next.getAttribute());
        assertEquals(NGSIConstants.QUERY_NOT, next.getOperator());
    }

    @Test
    public void testNotExistenceInOrQuery() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("temperature==20|!humidity", new Context());
        assertEquals("temperature", term.getAttribute());
        assertFalse(term.isNextAnd());
        QQueryTerm next = term.getNext();
        assertNotNull(next);
        assertEquals("humidity", next.getAttribute());
        assertEquals(NGSIConstants.QUERY_NOT, next.getOperator());
    }

    @Test
    public void testNotExistenceSqlContainsNot() throws ResponseException {
        Context ctx = new Context();
        QQueryTerm term = QueryParser.parseQuery("!temperature", ctx);
        StringBuilder sql = new StringBuilder();
        Tuple tuple = Tuple.tuple();
        term.toSql(sql, 1, tuple, false, true, null);
        String sqlStr = sql.toString();
        assertTrue(sqlStr.contains("NOT"), "Expected NOT in SQL but got: " + sqlStr);
    }

    @Test
    public void testNotExistenceSubAttributeSqlContainsNot() throws ResponseException {
        Context ctx = new Context();
        QQueryTerm term = QueryParser.parseQuery("!relatedParty.datasetId", ctx);
        StringBuilder sql = new StringBuilder();
        Tuple tuple = Tuple.tuple();
        term.toSql(sql, 1, tuple, false, true, null);
        String sqlStr = sql.toString();
        assertTrue(sqlStr.contains("NOT"), "Expected NOT in SQL but got: " + sqlStr);
    }

    @Test
    public void testNotExistenceInsideParentheses() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("temperature==20|(!relatedParty.datasetId)", new Context());
        assertFalse(term.isNextAnd());
        QQueryTerm next = term.getNext();
        assertNotNull(next);
        QQueryTerm child = next.getFirstChild();
        assertNotNull(child);
        assertEquals("relatedParty.datasetId", child.getAttribute());
        assertEquals(NGSIConstants.QUERY_NOT, child.getOperator());
    }

    @Test
    public void testInequalityOperatorUnaffected() throws ResponseException {
        QQueryTerm term = QueryParser.parseQuery("temperature!=\"hot\"", new Context());
        assertEquals("temperature", term.getAttribute());
        assertEquals(NGSIConstants.QUERY_UNEQUAL, term.getOperator());
        assertEquals("\"hot\"", term.getOperant());
    }
}
