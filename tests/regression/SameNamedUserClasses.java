// Copyright 2026 The JSpecify Authors
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//      http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

// Test case that the special cases for library methods apply only to the library classes and not
// to other classes with the same simple name, and that such classes do not crash the checker.

import java.util.function.Predicate;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
class SameNamedUserClasses {
  static class Arrays {
    static String copyOf(String s, int length) {
      return s;
    }
  }

  static class AtomicReference {
    AtomicReference() {}
  }

  static class Stream {
    Stream filter(Predicate<Object> predicate) {
      return this;
    }
  }

  static class Matcher {
    @Nullable String group() {
      return null;
    }
  }

  static class Field {
    @Nullable Object get(Object o) {
      return null;
    }
  }

  static class Objects {
    static void requireNonNull(@Nullable Object o) {}

    static boolean nonNull(@Nullable Object o) {
      return true;
    }
  }

  String arraysCopyOf(String s) {
    return Arrays.copyOf(s, 1);
  }

  Object atomicReference() {
    return new AtomicReference();
  }

  Object streamFilter(Stream s) {
    return s.filter(java.util.Objects::nonNull);
  }

  Object matcherGroup(Matcher m) {
    // :: error: (return.type.incompatible)
    return m.group();
  }

  Object fieldGet(Field f) {
    // :: error: (return.type.incompatible)
    return f.get(this);
  }

  Object objectsRequireNonNull(@Nullable Object o) {
    Objects.requireNonNull(o);
    // :: error: (return.type.incompatible)
    return o;
  }

  Object libraryMatcherGroup(java.util.regex.Matcher m) {
    return m.group();
  }

  Object libraryObjectsRequireNonNull(@Nullable Object o) {
    java.util.Objects.requireNonNull(o);
    return o;
  }

  java.util.stream.Stream<Object> filterNonNull(java.util.stream.Stream<@Nullable Object> s) {
    // :: error: (return.type.incompatible)
    return s.filter(Objects::nonNull);
  }

  java.util.stream.Stream<Object> filterLibraryNonNull(
      java.util.stream.Stream<@Nullable Object> s) {
    return s.filter(java.util.Objects::nonNull);
  }

  java.util.stream.Stream<Object> filterLibraryIsInstance(
      java.util.stream.Stream<@Nullable Object> s) {
    return s.filter(String.class::isInstance);
  }
}
