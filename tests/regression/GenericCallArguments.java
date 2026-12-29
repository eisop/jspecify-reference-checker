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

// Generic calls as arguments of a diamond or another generic call. The type arguments of a class's
// supertype and the parameter types of the outer call have annotated uses of type variables.

import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
class GenericCallArguments {
  static class Pair<A> {
    Pair(List<A> x, List<A> y) {}
  }

  static class Box<A> {
    Box(List<A> x) {}
  }

  abstract static class ImmutableCopy<E> implements List<E> {
    static <T> ImmutableCopy<T> copyOf(List<? extends T> l) {
      throw new AssertionError();
    }
  }

  static <T> List<T> empty() {
    throw new AssertionError();
  }

  static Pair<String> twoArguments() {
    return new Pair<>(empty(), empty());
  }

  static <Q> Pair<Q> twoArgumentsTypeVariable() {
    return new Pair<>(empty(), empty());
  }

  static Box<String> subtype(List<String> l) {
    return new Box<>(ImmutableCopy.copyOf(l));
  }

  static <Q> Box<Q> subtypeTypeVariable(List<Q> l) {
    return new Box<>(ImmutableCopy.copyOf(l));
  }

  static void nullableElements(List<@Nullable String> l) {
    // :: error: (type.arguments.not.inferred)
    ImmutableCopy.copyOf(l);
  }
}
