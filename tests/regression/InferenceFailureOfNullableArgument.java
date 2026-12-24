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

// Test case that a failure to infer the type arguments of a method whose type parameters have
// nullable bounds is reported: a nullable argument cannot flow into a List of non-null elements.

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
class InferenceFailureOfNullableArgument {
  static <T extends @Nullable Object> List<T> listOf(T element) {
    throw new UnsupportedOperationException();
  }

  List<String> ownMethod(@Nullable String s) {
    // :: error: type.arguments.not.inferred
    return listOf(s);
  }

  List<String> nullLiteral() {
    // :: error: type.arguments.not.inferred
    return listOf(null);
  }

  void assignment(@Nullable String s) {
    // :: error: type.arguments.not.inferred
    List<String> list = listOf(s);
  }

  List<String> singletonList(@Nullable String s) {
    // :: error: type.arguments.not.inferred
    return Collections.singletonList(s);
  }

  List<String> asList(@Nullable String s) {
    // :: error: type.arguments.not.inferred
    return Arrays.asList(s);
  }

  List<@Nullable String> nullableElements(@Nullable String s) {
    return listOf(s);
  }

  List<String> nonNullArgument(String s) {
    return listOf(s);
  }
}
