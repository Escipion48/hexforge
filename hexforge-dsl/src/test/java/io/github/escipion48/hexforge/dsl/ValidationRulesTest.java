package io.github.escipion48.hexforge.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.escipion48.hexforge.model.ModuleModel;
import io.github.escipion48.hexforge.model.ProjectSettings;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * One invalid module per semantic rule of docs/DSL.md. Each case must produce exactly one
 * diagnostic, with the rule's code, on the expected line. Lines count from the module header: line
 * 1 is {@code hexforge: 1}, line 2 is {@code module: shop}, the case body starts at line 3.
 */
class ValidationRulesTest {

    private static final String HEADER = "hexforge: 1\nmodule: shop\n";
    private static final String PRINCIPAL = "com.example.security.AuthenticatedUser";
    private static final Optional<ProjectSettings> SETTINGS =
            Optional.of(new ProjectSettings("com.example", 27, Optional.of(PRINCIPAL), false));

    /** An aggregate with a port, used by the cases that need one (lines 3-10). */
    private static final String ORDER =
            """
            aggregateRoot:
              Order:
                identity: { id: UUID }
                version: true
                fields: { total: long }
            secondaryPort:
              OrderPort:
                aggregate: Order
            """;

    record Case(String name, String module, String body, String code, int line) {
        Case(String name, String body, String code, int line) {
            this(name, "shop", body, code, line);
        }

        String source() {
            return "hexforge: 1\nmodule: " + module + "\n" + body;
        }

        @Override
        public String toString() {
            return code + ": " + name;
        }
    }

    static Stream<Case> invalidModules() {
        return Stream.of(
                new Case("module name is a keyword", "package", "", "reserved-word", 1),
                new Case(
                        "field name is a keyword",
                        """
                        valueObject:
                          Money:
                            fields: { default: long }
                        """,
                        "reserved-word",
                        5),
                new Case(
                        "type name shadows java.lang",
                        """
                        valueObject:
                          Integer:
                            fields: { value: long }
                        """,
                        "reserved-word",
                        4),
                new Case(
                        "two aggregate roots",
                        """
                        aggregateRoot:
                          Order:
                            identity: { id: UUID }
                          Invoice:
                            identity: { id: UUID }
                        """,
                        "multiple-aggregates",
                        6),
                new Case(
                        "field repeats the identity",
                        """
                        entity:
                          Line:
                            identity: { id: UUID }
                            fields:
                              id: UUID
                        """,
                        "duplicate-member",
                        7),
                new Case(
                        "static behavior",
                        """
                        entity:
                          Line:
                            identity: { id: UUID }
                            behaviors:
                              - static void check()
                        """,
                        "static-not-allowed",
                        7),
                new Case(
                        "signature without parentheses",
                        """
                        service:
                          Pricing:
                            methods:
                              - quote
                        """,
                        "signature-syntax",
                        6),
                new Case(
                        "parameter declared twice",
                        """
                        service:
                          Pricing:
                            methods:
                              - quote(long amount, long amount)
                        """,
                        "signature-syntax",
                        6),
                new Case(
                        "nullable return type",
                        """
                        service:
                          Pricing:
                            methods:
                              - String? quote()
                        """,
                        "signature-syntax",
                        6),
                new Case(
                        "unclosed generic",
                        """
                        valueObject:
                          Basket:
                            fields: { items: List<String }
                        """,
                        "type-syntax",
                        5),
                new Case(
                        "ext type without package",
                        """
                        valueObject:
                          Basket:
                            fields: { owner: "ext:Owner" }
                        """,
                        "type-syntax",
                        5),
                new Case(
                        "undeclared type",
                        """
                        valueObject:
                          Basket:
                            fields: { total: Money }
                        """,
                        "unknown-type",
                        5),
                new Case(
                        "generic arguments on a non-generic type",
                        """
                        valueObject:
                          Basket:
                            fields: { items: Bag<String> }
                        """,
                        "unknown-type",
                        5),
                new Case(
                        "unknown type in a signature",
                        """
                        service:
                          Pricing:
                            methods:
                              - quote(Money amount)
                        """,
                        "unknown-type",
                        6),
                new Case(
                        "nullable identity",
                        """
                        entity:
                          Line:
                            identity: { id: "UUID?" }
                        """,
                        "identity-type",
                        5),
                new Case(
                        "aggregate used as a field type",
                        """
                        aggregateRoot:
                          Order:
                            identity: { id: UUID }
                        domainEvent:
                          OrderPlaced:
                            fields: { order: Order }
                        """,
                        "aggregate-reference",
                        8),
                new Case(
                        "Pageable in a command",
                        """
                        command:
                          Purge:
                            fields: { pageable: Pageable }
                        """,
                        "type-not-allowed",
                        5),
                new Case(
                        "PagedResponse in a field",
                        """
                        valueObject:
                          Report:
                            fields: { rows: PagedResponse<String> }
                        """,
                        "type-not-allowed",
                        5),
                new Case(
                        "nullable returns",
                        """
                        queryModel:
                          FindPrice:
                            returns: long?
                        """,
                        "type-not-allowed",
                        4),
                new Case(
                        "notBlank on a number",
                        """
                        valueObject:
                          Money:
                            fields:
                              amount: { type: long, notBlank: true }
                        """,
                        "constraint-type",
                        6),
                new Case(
                        "size on a number",
                        """
                        valueObject:
                          Money:
                            fields:
                              amount: { type: long, size: { max: 3 } }
                        """,
                        "constraint-type",
                        6),
                new Case(
                        "min greater than max",
                        """
                        valueObject:
                          Money:
                            fields:
                              amount: { type: long, min: 10, max: 1 }
                        """,
                        "constraint-range",
                        6),
                new Case(
                        "invalid regular expression",
                        """
                        valueObject:
                          Money:
                            fields:
                              currency: { type: String, pattern: "[A-Z" }
                        """,
                        "constraint-pattern",
                        6),
                new Case(
                        "command named with the Command suffix",
                        """
                        command:
                          PayCommand: {}
                        """,
                        "redundant-suffix",
                        4),
                new Case(
                        "throws named with the Exception suffix",
                        """
                        command:
                          Pay:
                            throws: [PaymentRejectedException]
                        """,
                        "redundant-suffix",
                        4),
                new Case(
                        "port for an undeclared aggregate",
                        """
                        secondaryPort:
                          InvoicePort:
                            aggregate: Invoice
                        """,
                        "unknown-aggregate",
                        4),
                new Case(
                        "finder by an unknown field",
                        ORDER
                                + """
                                    persistence:
                                      finders:
                                        findByCustomer: { by: [customer], returns: optional }
                                """,
                        "unknown-finder-field",
                        13),
                new Case(
                        "existsBy finder returning a list",
                        ORDER
                                + """
                                    persistence:
                                      finders:
                                        existsByTotal: { by: [total], returns: list }
                                """,
                        "finder-returns",
                        13),
                new Case(
                        "crud without aggregate",
                        """
                        command:
                          Pay:
                            crud: create
                        """,
                        "crud-requires-port",
                        4),
                new Case(
                        "crud without port",
                        """
                        aggregateRoot:
                          Order:
                            identity: { id: UUID }
                        command:
                          DeleteOrder:
                            fields: { id: UUID }
                            crud: delete
                        """,
                        "crud-requires-port",
                        7),
                new Case(
                        "crud update without version",
                        """
                        aggregateRoot:
                          Order:
                            identity: { id: UUID }
                        secondaryPort:
                          OrderPort:
                            aggregate: Order
                        command:
                          UpdateOrder:
                            fields: { id: UUID }
                            crud: update
                        """,
                        "crud-requires-version",
                        10),
                new Case(
                        "crud read without the identity field",
                        ORDER
                                + """
                                queryModel:
                                  GetOrder:
                                    fields: { orderId: UUID }
                                    returns: Order
                                    crud: read
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud create returning something else",
                        ORDER
                                + """
                                command:
                                  PlaceOrder:
                                    fields: { total: long }
                                    returns: long
                                    crud: create
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud list returning a slice",
                        ORDER
                                + """
                                queryModel:
                                  ListOrders:
                                    fields: { pageable: Pageable }
                                    returns: SliceResponse<Order>
                                    crud: list
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud list of something else than the aggregate",
                        ORDER
                                + """
                                queryModel:
                                  ListOrders:
                                    fields: { pageable: Pageable }
                                    returns: PagedResponse<String>
                                    crud: list
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud create without every aggregate field",
                        ORDER
                                + """
                                command:
                                  PlaceOrder: { crud: create }
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud create with a field of another type",
                        ORDER
                                + """
                                command:
                                  PlaceOrder:
                                    fields: { total: int }
                                    crud: create
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud update with a field the aggregate does not have",
                        ORDER
                                + """
                                command:
                                  UpdateOrder:
                                    fields: { id: UUID, note: String }
                                    crud: update
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "crud delete returning a value",
                        ORDER
                                + """
                                command:
                                  DeleteOrder:
                                    fields: { id: UUID }
                                    returns: boolean
                                    crud: delete
                                """,
                        "crud-shape",
                        12),
                new Case(
                        "endpoint handles nothing",
                        """
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: GET, path: "", handles: GetShop, access: public }
                        """,
                        "unknown-handles",
                        7),
                new Case(
                        "path variable that is not a field",
                        """
                        command:
                          Pay: { fields: { amount: long } }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            path: /shop
                            endpoints:
                              - { method: POST, path: "/{id}", handles: Pay, access: public }
                        """,
                        "path-variable",
                        10),
                new Case(
                        "unbalanced braces in a path",
                        """
                        command:
                          Pay: { fields: { id: UUID } }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "/{id", handles: Pay, access: public }
                        """,
                        "path-variable",
                        9),
                new Case(
                        "status for an exception nobody throws",
                        """
                        command:
                          Pay: { throws: [PaymentRejected] }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            errors: { PaymentRejected: 422, CardExpired: 402 }
                        """,
                        "unknown-exception",
                        8),
                new Case(
                        "custom request for an unknown operation",
                        """
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            requests:
                              PayRequest: { for: Pay, fields: [amount] }
                        """,
                        "unknown-operation",
                        7),
                new Case(
                        "custom request with a field the command does not have",
                        """
                        command:
                          Pay: { fields: { amount: long } }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            requests:
                              PayRequest: { for: Pay, fields: [amount, currency] }
                        """,
                        "unknown-field",
                        9),
                new Case(
                        "custom response from an unknown type",
                        """
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            responses:
                              ReceiptResponse: { from: Receipt, fields: [total] }
                        """,
                        "unknown-type",
                        7),
                new Case(
                        "custom response with a field the type does not have",
                        """
                        valueObject:
                          Receipt:
                            fields: { total: long }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            responses:
                              ReceiptResponse: { from: Receipt, fields: [tax] }
                        """,
                        "unknown-field",
                        10),
                new Case(
                        "custom response named like a module type",
                        """
                        valueObject:
                          Receipt:
                            fields: { total: long }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            responses:
                              Receipt: { from: Receipt, fields: [total] }
                        """,
                        "name-collision",
                        10),
                new Case(
                        "same method and path twice",
                        """
                        command:
                          Pay: { fields: { id: UUID } }
                          Refund: { fields: { id: UUID } }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "/{id}", handles: Pay, access: public }
                              - { method: POST, path: "/{id}", handles: Refund, access: public }
                        """,
                        "endpoint-duplicate",
                        11),
                new Case(
                        "owner-or-admin without requester",
                        """
                        command:
                          Pay: { fields: { id: UUID } }
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "/{id}", handles: Pay, access: owner-or-admin }
                        """,
                        "owner-requires-requester",
                        9),
                new Case(
                        "requester of another type than the principal",
                        """
                        command:
                          Pay:
                            fields:
                              requester: ext:com.example.security.Someone
                              id: UUID
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "/{id}", handles: Pay, access: owner-or-admin }
                        """,
                        "requester-type",
                        12),
                new Case(
                        "two elements generate the same class",
                        """
                        valueObject:
                          PayUseCase:
                            fields: { ok: boolean }
                        command:
                          Pay: {}
                        """,
                        "name-collision",
                        7),
                new Case(
                        "value objects referencing each other",
                        """
                        valueObject:
                          Node:
                            fields: { edges: List<Edge> }
                          Edge:
                            fields: { target: Node }
                        """,
                        "value-object-cycle",
                        4));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidModules")
    void shouldReportTheRuleOnItsLineWhenTheModuleBreaksIt(Case invalid) {
        Loaded<ModuleModel> loaded =
                new ModuleLoader().load("shop.hexforge.yaml", invalid.source(), SETTINGS);

        assertThat(loaded.value()).isEmpty();
        assertThat(loaded.diagnostics())
                .singleElement()
                .satisfies(d -> {
                    assertThat(d.code()).isEqualTo(invalid.code());
                    assertThat(d.location().line()).isEqualTo(invalid.line());
                });
    }

    @Test
    void shouldSkipTheRequesterTypeCheckWhenThereAreNoProjectSettings() {
        String yaml =
                HEADER
                        + """
                        command:
                          Pay:
                            fields:
                              requester: ext:com.example.security.Someone
                              id: UUID
                        primaryAdapter:
                          ShopController:
                            kit: rest
                            endpoints:
                              - { method: POST, path: "/{id}", handles: Pay, access: owner-or-admin }
                        """;

        Loaded<ModuleModel> loaded =
                new ModuleLoader().load("shop.hexforge.yaml", yaml, Optional.empty());

        assertThat(loaded.diagnostics()).isEmpty();
    }

    /** The codes of {@link RuleCodes}, of the DSL.md table and of these cases are the same set. */
    @Test
    void shouldDocumentExactlyTheTestedRuleCodesWhenDslReferenceIsRead() throws IOException {
        String dsl = Files.readString(Path.of("..", "docs", "DSL.md"), StandardCharsets.UTF_8);
        String rules = dsl.substring(dsl.indexOf("## Validation rules"));
        Matcher codes = Pattern.compile("^\\| `([a-z-]+)` \\|", Pattern.MULTILINE).matcher(rules);
        Set<String> documented = new TreeSet<>();
        while (codes.find()) {
            documented.add(codes.group(1));
        }
        Set<String> tested = new TreeSet<>(Set.of("yaml-syntax", "schema"));
        invalidModules().map(Case::code).forEach(tested::add);

        assertThat(documented).isEqualTo(tested);
        assertThat(documented).isEqualTo(new TreeSet<>(RuleCodes.ALL));
    }
}
