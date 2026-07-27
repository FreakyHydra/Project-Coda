package com.freakyhydra.coda.api;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PermissionNodeValidationTest {

    @Test
    void validSimpleNode() {
        assertTrue(PermissionNode.isValid("coda.command.coda"));
    }

    @Test
    void validWildcardNode() {
        assertTrue(PermissionNode.isValid("coda.admin.*"));
    }

    @Test
    void validNestedNode() {
        assertTrue(PermissionNode.isValid("coda.permissions.view"));
    }

    @Test
    void validNegatedNode() {
        assertTrue(PermissionNode.isValid("-coda.ranks.delete"));
    }

    @Test
    void invalidUppercase() {
        assertFalse(PermissionNode.isValid("Coda.Command"));
    }

    @Test
    void invalidEmpty() {
        assertFalse(PermissionNode.isValid(""));
    }

    @Test
    void invalidNull() {
        assertFalse(PermissionNode.isValid(null));
    }

    @Test
    void invalidJustDot() {
        assertFalse(PermissionNode.isValid("."));
    }

    @Test
    void invalidDoubleDot() {
        assertFalse(PermissionNode.isValid("coda..command"));
    }

    @Test
    void invalidTrailingDot() {
        assertFalse(PermissionNode.isValid("coda.command."));
    }

    @Test
    void invalidLeadingDot() {
        assertFalse(PermissionNode.isValid(".coda.command"));
    }

    @Test
    void validSingleSegment() {
        assertTrue(PermissionNode.isValid("coda"));
    }

    @Test
    void wildcardMatch() {
        PermissionNode node = PermissionNode.parse("coda.admin.*");
        assertTrue(node.matches("coda.admin.modify"));
        assertTrue(node.matches("coda.admin"));
        assertFalse(node.matches("coda.command.coda"));
    }

    @Test
    void exactMatch() {
        PermissionNode node = PermissionNode.parse("coda.command.coda");
        assertTrue(node.matches("coda.command.coda"));
        assertFalse(node.matches("coda.command.other"));
    }

    @Test
    void negatedParse() {
        PermissionNode node = PermissionNode.parse("-coda.ranks.delete");
        assertTrue(node.isNegated());
        assertEquals("coda.ranks.delete", node.node());
    }

    @Test
    void nonNegatedParse() {
        PermissionNode node = PermissionNode.parse("coda.command.coda");
        assertFalse(node.isNegated());
        assertEquals("coda.command.coda", node.node());
    }

    @Test
    void fullNode() {
        PermissionNode negated = PermissionNode.parse("-coda.ranks.delete");
        assertEquals("-coda.ranks.delete", negated.fullNode());

        PermissionNode normal = PermissionNode.parse("coda.command.coda");
        assertEquals("coda.command.coda", normal.fullNode());
    }

    @Test
    void invalidCreation() {
        assertThrows(IllegalArgumentException.class, () -> {
            new PermissionNode("INVALID", false, "");
        });
    }

    @Test
    void nullNodeThrows() {
        assertThrows(NullPointerException.class, () -> {
            new PermissionNode(null, false, "");
        });
    }
}