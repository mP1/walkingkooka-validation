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

package walkingkooka.validation;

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
 * A {@link List} that holds nullable {@link ValueType valueTypes}.
 */
public final class ValueTypeList extends AbstractList<ValueType>
    implements ImmutableListDefaults<ValueTypeList, ValueType>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    public final static ValueTypeList EMPTY = new ValueTypeList(Lists.empty());

    /**
     * Accepts a {@link StringLikeList} converting non null and non empty into a {@link ValueType}. Null or empty strings
     * will become null {@link ValueType}.
     */
    public static ValueTypeList fromStringLikeList(final StringLikeList strings) {
        Objects.requireNonNull(strings, "strings");

        return EMPTY.setElements(
            strings.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                        null :
                        ValueType.parseOrFail(string)
                ).collect(Collectors.toList())
        );
    }

    // @VisibleForTesting
    ValueTypeList(final List<ValueType> list) {
        super();
        this.list = list;
    }

    @Override
    public ValueType get(final int index) {
        return this.list.get(index);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public ValueTypeList setElements(final Collection<ValueType> elements) {
        return (ValueTypeList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<ValueType> collection) -> collection instanceof ValueTypeList,
                this::elementCheck,
                this::replaceValueTypes
            );
    }

    @Override
    public ValueTypeList subList(final int from,
                                 final int to) {
        return (ValueTypeList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceValueTypes(
                    this.list.subList(
                        from,
                        to
                    )
                )
            );
    }

    private ValueTypeList replaceValueTypes(final List<ValueType> valueTypes) {
        return valueTypes.isEmpty() ?
            EMPTY :
            new ValueTypeList(valueTypes);
    }

    @Override
    public void elementCheck(final ValueType valueType) {
        // null is allowed
    }

    private final List<ValueType> list;

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final ValueType valueType) -> null == valueType ?
                            "" :
                            valueType.toString()
                    ).collect(Collectors.toList())
            );
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(ValueTypeList.class),
            ValueTypeList::unmarshall,
            ValueTypeList::marshall,
            ValueTypeList.class
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshall(this.csvStringList());
    }

    static ValueTypeList unmarshall(final JsonNode node,
                                    final JsonNodeUnmarshallContext context) {
        return ValueTypeList.fromStringLikeList(
            context.unmarshall(
                node,
                CsvStringList.class
            )
        );
    }
}
