package com.marrybye.retromcrenewed.modules.commands.nbt;

import java.math.BigInteger;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;

import com.marrybye.retromcrenewed.common.brigadier.StringReader;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.CommandSyntaxException;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.DynamicCommandExceptionType;
import com.marrybye.retromcrenewed.common.brigadier.exceptions.SimpleCommandExceptionType;
import com.marrybye.retromcrenewed.modules.commands.Errors;

/**
 * Reads NBT as text by the rules of SnbtGrammar in 26.4. It also remembers what could stand at the end of an unfinished
 * text, for the suggestions of NbtHints.
 */
public final class SnbtReader {

    public static final SimpleCommandExceptionType ERROR_TRAILING = Errors.simple("argument.nbt.trailing");
    private static final SimpleCommandExceptionType ERROR_EXPECTED_COMPOUND = Errors
        .simple("argument.nbt.expected.compound");
    private static final DynamicCommandExceptionType ERROR_NUMBER = Errors.dynamic("snbt.parser.number_parse_failure");
    private static final DynamicCommandExceptionType ERROR_HEX_ESCAPE = Errors
        .dynamic("snbt.parser.expected_hex_escape");
    private static final DynamicCommandExceptionType ERROR_CODEPOINT = Errors.dynamic("snbt.parser.invalid_codepoint");
    private static final DynamicCommandExceptionType ERROR_OPERATION = Errors.dynamic("snbt.parser.no_such_operation");
    private static final SimpleCommandExceptionType ERROR_INTEGER_TYPE = Errors
        .simple("snbt.parser.expected_integer_type");
    private static final SimpleCommandExceptionType ERROR_NEGATIVE = Errors
        .simple("snbt.parser.expected_non_negative_number");
    private static final SimpleCommandExceptionType ERROR_ARRAY_TYPE = Errors
        .simple("snbt.parser.invalid_array_element_type");
    private static final SimpleCommandExceptionType ERROR_UNQUOTED_START = Errors
        .simple("snbt.parser.invalid_unquoted_start");
    private static final SimpleCommandExceptionType ERROR_UNQUOTED = Errors
        .simple("snbt.parser.expected_unquoted_string");
    private static final SimpleCommandExceptionType ERROR_STRING = Errors.simple("snbt.parser.invalid_string_contents");
    private static final SimpleCommandExceptionType ERROR_UNDERSCORE = Errors
        .simple("snbt.parser.underscore_not_allowed");
    private static final SimpleCommandExceptionType ERROR_EMPTY_KEY = Errors.simple("snbt.parser.empty_key");
    private static final SimpleCommandExceptionType ERROR_LEADING_ZERO = Errors
        .simple("snbt.parser.leading_zero_not_allowed");
    private static final SimpleCommandExceptionType ERROR_INFINITY = Errors.simple("snbt.parser.infinity_not_allowed");
    private static final SimpleCommandExceptionType ERROR_UUID = Errors.simple("snbt.parser.expected_string_uuid");
    private static final SimpleCommandExceptionType ERROR_BOOL = Errors
        .simple("snbt.parser.expected_number_or_boolean");

    private static final Dynamic2CommandExceptionType ERROR_MIXED = Errors.dynamic2("argument.nbt.list.mixed");

    private static final String EXPONENT = "(?:[eE][+-]?[0-9_]+)";
    private static final Pattern FLOAT = Pattern.compile(
        "[+-]?(?:(?:[0-9_]+\\.[0-9_]*|\\.[0-9_]+)" + EXPONENT
            + "?[fFdD]?|[0-9_]+"
            + EXPONENT
            + "[fFdD]?|[0-9_]+[fFdD])");
    private static final Pattern INTEGER = Pattern
        .compile("([+-]?)(?:0[xX]([0-9a-fA-F_]+)|0[bB]([01_]+)|([0-9_]+))([uUsS][bBsSiIlL]|[bBsSiIlL])?");

    /** What the text ends with. */
    public enum Expected {
        NOTHING,
        KEY,
        VALUE,
        NEXT
    }

    private final StringReader reader;
    private final Deque<String> path = new ArrayDeque<>();
    private Expected expected = Expected.VALUE;
    private int expectedAt;
    private Set<String> usedKeys = Collections.emptySet();

    private boolean mixedLists;

    public SnbtReader(StringReader reader) {
        this.reader = reader;
        this.expectedAt = reader.getCursor();
    }

    /**
     * Allows lists of different things, which 26.4 writes as compounds with an empty key. Only for data that does not
     * get into the world, because 1.7.10 cannot read them.
     */
    public SnbtReader withMixedLists() {
        this.mixedLists = true;
        return this;
    }

    public static NBTTagCompound readCompound(StringReader reader) throws CommandSyntaxException {
        return new SnbtReader(reader).readCompound();
    }

    public NBTTagCompound readCompound() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        if (!this.reader.canRead() || this.reader.peek() != '{')
            throw ERROR_EXPECTED_COMPOUND.createWithContext(this.reader);
        return readMap();
    }

    public NBTBase readValue() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        expect(Expected.VALUE);
        if (!this.reader.canRead()) throw ERROR_UNQUOTED.createWithContext(this.reader);
        char c = this.reader.peek();
        if (c == '{') return readMap();
        if (c == '[') return readList();
        if (c == '"' || c == '\'') {
            this.expected = Expected.NOTHING;
            return new NBTTagString(readQuoted());
        }
        if (startsNumber(c)) {
            NBTBase number = readNumber();
            if (number != null) return number;
            throw ERROR_UNQUOTED_START.createWithContext(this.reader);
        }
        String word = readUnquoted();
        if (this.reader.canRead() && this.reader.peek() == '(') return readOperation(word);
        if ("true".equalsIgnoreCase(word)) return new NBTTagByte((byte) 1);
        if ("false".equalsIgnoreCase(word)) return new NBTTagByte((byte) 0);
        return new NBTTagString(word);
    }

    private void expect(Expected what) {
        this.expected = what;
        this.expectedAt = this.reader.getCursor();
    }

    public Expected getExpected() {
        return this.expected;
    }

    public int getExpectedAt() {
        return this.expectedAt;
    }

    /** Keys from the outside to the inside; "[]" is an element of a list. */
    public List<String> getPath() {
        return new ArrayList<>(this.path);
    }

    public Set<String> getUsedKeys() {
        return this.usedKeys;
    }

    private NBTTagCompound readMap() throws CommandSyntaxException {
        this.reader.expect('{');
        NBTTagCompound result = new NBTTagCompound();
        Set<String> keys = new HashSet<>();
        while (true) {
            this.reader.skipWhitespace();
            this.usedKeys = keys;
            expect(Expected.KEY);
            if (this.reader.canRead() && this.reader.peek() == '}') break;
            int start = this.reader.getCursor();
            String key = this.reader.canRead() && isQuote(this.reader.peek()) ? readQuoted() : readUnquoted();
            if (key.isEmpty()) {
                this.reader.setCursor(start);
                throw ERROR_EMPTY_KEY.createWithContext(this.reader);
            }
            if (this.reader.canRead()) this.expected = Expected.NOTHING;
            this.reader.skipWhitespace();
            this.reader.expect(':');
            this.path.addLast(key);
            result.setTag(key, readValue());
            this.path.removeLast();
            keys.add(key);
            this.usedKeys = keys;
            if (!readSeparator('}')) break;
        }
        this.reader.expect('}');
        expect(Expected.NOTHING);
        return result;
    }

    /** Returns whether another element may follow. A comma is allowed after the last one. */
    private boolean readSeparator(char end) {
        this.reader.skipWhitespace();
        expect(Expected.NEXT);
        this.closing = end;
        if (!this.reader.canRead() || this.reader.peek() != ',') return false;
        this.reader.skip();
        return true;
    }

    private char closing = '}';

    public char getClosing() {
        return this.closing;
    }

    private NBTBase readList() throws CommandSyntaxException {
        this.reader.expect('[');
        this.reader.skipWhitespace();
        if (this.reader.canRead(2) && this.reader.peek(1) == ';' && "BIL".indexOf(this.reader.peek()) >= 0)
            return readArray();
        List<NBTBase> values = new ArrayList<>();
        this.path.addLast("[]");
        while (true) {
            this.reader.skipWhitespace();
            expect(Expected.VALUE);
            if (this.reader.canRead() && this.reader.peek() == ']') break;
            values.add(readValue());
            if (!readSeparator(']')) break;
        }
        this.path.removeLast();
        this.reader.expect(']');
        expect(Expected.NOTHING);
        if (this.mixedLists && values.stream()
            .anyMatch(
                value -> value.getId() != values.get(0)
                    .getId()))
            values.replaceAll(SnbtReader::wrap);
        if (!values.isEmpty() && !(values.get(0) instanceof NBTBase.NBTPrimitive)) {
            for (NBTBase value : values) checkSameType(values.get(0), value);
        } else {
            for (NBTBase value : values)
                if (!(value instanceof NBTBase.NBTPrimitive)) checkSameType(values.get(0), value);
        }
        return NbtTools.listOf(values);
    }

    private static NBTBase wrap(NBTBase value) {
        if (value instanceof NBTTagCompound) return value;
        NBTTagCompound wrapper = new NBTTagCompound();
        wrapper.setTag("", value);
        return wrapper;
    }

    /** Lists of 26.4 may be mixed, those of 1.7.10 not. */
    private void checkSameType(NBTBase first, NBTBase value) throws CommandSyntaxException {
        if (first.getId() != value.getId())
            throw ERROR_MIXED.createWithContext(this.reader, NbtTools.typeName(value), NbtTools.typeName(first));
    }

    /** 1.7.10 knows no arrays of long numbers. They become lists. */
    private NBTBase readArray() throws CommandSyntaxException {
        char type = this.reader.read();
        this.reader.skip();
        this.expected = Expected.NOTHING;
        List<NBTBase> values = new ArrayList<>();
        while (true) {
            this.reader.skipWhitespace();
            if (this.reader.canRead() && this.reader.peek() == ']') break;
            NBTBase value = this.reader.canRead() ? readNumber() : null;
            if (value == null) throw ERROR_INTEGER_TYPE.createWithContext(this.reader);
            int id = value.getId();
            if (id > 4 || type == 'B' && id > 1 && id != 3 || type == 'I' && id > 3)
                throw ERROR_ARRAY_TYPE.createWithContext(this.reader);
            values.add(value);
            if (!readSeparator(']')) break;
        }
        this.reader.expect(']');
        expect(Expected.NOTHING);
        if (type == 'L') {
            NBTTagList list = new NBTTagList();
            for (NBTBase value : values) list.appendTag(new NBTTagLong(((NBTBase.NBTPrimitive) value).func_150291_c()));
            return list;
        }
        if (type == 'I') {
            int[] ints = new int[values.size()];
            for (int i = 0; i < ints.length; i++) ints[i] = ((NBTBase.NBTPrimitive) values.get(i)).func_150287_d();
            return new NBTTagIntArray(ints);
        }
        byte[] bytes = new byte[values.size()];
        for (int i = 0; i < bytes.length; i++) bytes[i] = ((NBTBase.NBTPrimitive) values.get(i)).func_150290_f();
        return new NBTTagByteArray(bytes);
    }

    private NBTBase readOperation(String name) throws CommandSyntaxException {
        this.reader.expect('(');
        this.expected = Expected.NOTHING;
        List<NBTBase> arguments = new ArrayList<>();
        while (true) {
            this.reader.skipWhitespace();
            if (this.reader.canRead() && this.reader.peek() == ')') break;
            arguments.add(readValue());
            if (!readSeparator(')')) break;
        }
        this.reader.expect(')');
        expect(Expected.NOTHING);
        NBTBase argument = arguments.size() == 1 ? arguments.get(0) : null;
        if (argument != null && "bool".equals(name)) {
            if (!(argument instanceof NBTBase.NBTPrimitive number)) throw ERROR_BOOL.createWithContext(this.reader);
            return new NBTTagByte((byte) (number.func_150286_g() != 0.0D ? 1 : 0));
        }
        if (argument != null && "uuid".equals(name)) {
            try {
                UUID id = UUID.fromString(argument instanceof NBTTagString text ? text.func_150285_a_() : "");
                long most = id.getMostSignificantBits();
                long least = id.getLeastSignificantBits();
                return new NBTTagIntArray(
                    new int[] { (int) (most >> 32), (int) most, (int) (least >> 32), (int) least });
            } catch (IllegalArgumentException e) {
                throw ERROR_UUID.createWithContext(this.reader);
            }
        }
        throw ERROR_OPERATION.createWithContext(this.reader, name + "/" + arguments.size());
    }

    private static boolean startsNumber(char c) {
        return c >= '0' && c <= '9' || c == '+' || c == '-' || c == '.';
    }

    private static boolean isQuote(char c) {
        return c == '"' || c == '\'';
    }

    private String readUnquoted() throws CommandSyntaxException {
        String word = this.reader.readUnquotedString();
        if (word.isEmpty()) throw ERROR_UNQUOTED.createWithContext(this.reader);
        return word;
    }

    private String match(Matcher matcher) {
        String text = matcher.group();
        this.reader.setCursor(this.reader.getCursor() + text.length());
        return text;
    }

    private NBTBase readNumber() throws CommandSyntaxException {
        String rest = this.reader.getRemaining();
        Matcher matcher = FLOAT.matcher(rest);
        // 0b1f is binary, 0x1d is hexadecimal.
        if (matcher.lookingAt()) return readFloat(match(matcher));
        matcher = INTEGER.matcher(rest);
        return matcher.lookingAt() ? readInteger(matcher) : null;
    }

    private NBTBase readFloat(String text) throws CommandSyntaxException {
        checkUnderscores(text);
        String digits = text.replace("_", "");
        try {
            if (digits.endsWith("f") || digits.endsWith("F")) {
                float value = Float.parseFloat(digits);
                if (Float.isInfinite(value)) throw ERROR_INFINITY.createWithContext(this.reader);
                return new NBTTagFloat(value);
            }
            double value = Double.parseDouble(digits);
            if (Double.isInfinite(value)) throw ERROR_INFINITY.createWithContext(this.reader);
            return new NBTTagDouble(value);
        } catch (NumberFormatException e) {
            throw ERROR_NUMBER.createWithContext(this.reader, e.getMessage());
        }
    }

    private void checkUnderscores(String text) throws CommandSyntaxException {
        if (text.matches(".*(?:^|[^0-9a-fA-F_])_.*|.*_(?:$|[^0-9a-fA-F_]).*"))
            throw ERROR_UNDERSCORE.createWithContext(this.reader);
    }

    private NBTBase readInteger(Matcher matcher) throws CommandSyntaxException {
        match(matcher);
        int radix = matcher.group(2) != null ? 16 : matcher.group(3) != null ? 2 : 10;
        String digits = matcher.group(radix == 16 ? 2 : radix == 2 ? 3 : 4);
        if (digits.startsWith("_") || digits.endsWith("_")) throw ERROR_UNDERSCORE.createWithContext(this.reader);
        digits = digits.replace("_", "");
        if (radix == 10 && digits.length() > 1 && digits.charAt(0) == '0')
            throw ERROR_LEADING_ZERO.createWithContext(this.reader);
        String suffix = matcher.group(5) == null ? ""
            : matcher.group(5)
                .toLowerCase(Locale.ROOT);
        // Hexadecimal and binary numbers are unsigned if nothing else is said.
        boolean unsigned = suffix.length() == 2 ? suffix.charAt(0) == 'u' : radix != 10;
        boolean negative = "-".equals(matcher.group(1));
        if (unsigned && negative) throw ERROR_NEGATIVE.createWithContext(this.reader);
        char type = suffix.isEmpty() ? 'i' : suffix.charAt(suffix.length() - 1);
        int bits = type == 'b' ? 8 : type == 's' ? 16 : type == 'i' ? 32 : 64;
        BigInteger value = new BigInteger((negative ? "-" : "") + digits, radix);
        if (unsigned ? value.bitLength() > bits : value.bitLength() > bits - 1)
            throw ERROR_NUMBER.createWithContext(this.reader, "out of range: " + value);
        return switch (type) {
            case 'b' -> new NBTTagByte(value.byteValue());
            case 's' -> new NBTTagShort(value.shortValue());
            case 'i' -> new NBTTagInt(value.intValue());
            default -> new NBTTagLong(value.longValue());
        };
    }

    private String readQuoted() throws CommandSyntaxException {
        char quote = this.reader.read();
        StringBuilder text = new StringBuilder();
        while (this.reader.canRead()) {
            char c = this.reader.read();
            if (c == quote) return text.toString();
            if (c == '\\') readEscape(text);
            else text.append(c);
        }
        throw ERROR_STRING.createWithContext(this.reader);
    }

    private void readEscape(StringBuilder text) throws CommandSyntaxException {
        if (!this.reader.canRead()) throw ERROR_STRING.createWithContext(this.reader);
        char c = this.reader.read();
        switch (c) {
            case 'b' -> text.append('\b');
            case 's' -> text.append(' ');
            case 't' -> text.append('\t');
            case 'n' -> text.append('\n');
            case 'f' -> text.append('\f');
            case 'r' -> text.append('\r');
            case '\\', '\'', '"' -> text.append(c);
            case 'x' -> text.appendCodePoint(readHex(2));
            case 'u' -> text.appendCodePoint(readHex(4));
            case 'U' -> text.appendCodePoint(readHex(8));
            default -> throw ERROR_STRING.createWithContext(this.reader);
        }
    }

    private int readHex(int length) throws CommandSyntaxException {
        String rest = this.reader.getRemaining();
        if (rest.length() < length || !rest.substring(0, length)
            .matches("[0-9a-fA-F]+")) throw ERROR_HEX_ESCAPE.createWithContext(this.reader, length);
        this.reader.setCursor(this.reader.getCursor() + length);
        long code = Long.parseLong(rest.substring(0, length), 16);
        if (code > Character.MAX_CODE_POINT)
            throw ERROR_CODEPOINT.createWithContext(this.reader, String.format(Locale.ROOT, "U+%08X", code));
        return (int) code;
    }
}
