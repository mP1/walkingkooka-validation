/*
 * Copyright 2025 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.validation.provider;

import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A {@link List} that holds nullable {@link ValidatorSelector validatorSelector}.
 */
public final class ValidatorSelectorList extends AbstractList<ValidatorSelector>
    implements ImmutableListDefaults<ValidatorSelectorList, ValidatorSelector>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    public static ValidatorSelectorList fromStringLikeList(final StringLikeList stringLikeList) {
        Objects.requireNonNull(stringLikeList, "stringLikeList");

        return EMPTY.setElements(
            stringLikeList.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                        null :
                        ValidatorSelector.parse(string)
                ).collect(Collectors.toList())
        );
    }

    public final static ValidatorSelectorList EMPTY = new ValidatorSelectorList(Lists.empty());

    // @VisibleForTesting
    ValidatorSelectorList(final List<ValidatorSelector> list) {
        super();
        this.list = list;
    }

    @Override
    public ValidatorSelector get(final int index) {
        return this.list.get(index);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public ValidatorSelectorList setElements(final Collection<ValidatorSelector> elements) {
        return (ValidatorSelectorList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<ValidatorSelector> collection) -> collection instanceof ValidatorSelectorList,
                this::elementCheck,
                this::replaceValidatorSelectors
            );
    }

    @Override
    public ValidatorSelectorList subList(final int from,
                                         final int to) {
        return (ValidatorSelectorList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceValidatorSelectors(
                    this.list.subList(
                        from,
                        to
                    )
                )
            );
    }

    private ValidatorSelectorList replaceValidatorSelectors(final List<ValidatorSelector> validatorSelectors) {
        return validatorSelectors.isEmpty() ?
            EMPTY :
            new ValidatorSelectorList(validatorSelectors);
    }

    @Override
    public void elementCheck(final ValidatorSelector validatorSelector) {
        // allow null
    }

    private final List<ValidatorSelector> list;

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final ValidatorSelector validatorSelector) -> null != validatorSelector ?
                            validatorSelector.text() :
                            ""
                    ).collect(Collectors.toList())
            );
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(ValidatorSelectorList.class),
            ValidatorSelectorList::unmarshall,
            ValidatorSelectorList::marshall,
            ValidatorSelectorList.class
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshall(this.csvStringList());
    }

    static ValidatorSelectorList unmarshall(final JsonNode node,
                                            final JsonNodeUnmarshallContext context) {
        return ValidatorSelectorList.fromStringLikeList(
            context.unmarshall(
                node,
                CsvStringList.class
            )
        );
    }
}
