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

// `filter(x -> x != null)` makes the elements of a stream non-null. A lambda that compares another
// expression with null does not.

import java.util.stream.Stream;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
class StreamFilterNotNull {
  Stream<Object> parameter(Stream<@Nullable Object> s) {
    return s.filter(x -> x != null);
  }

  Stream<Object> parenthesized(Stream<@Nullable Object> s) {
    return s.filter(x -> (x) != null);
  }

  Stream<Object> cast(Stream<@Nullable Object> s) {
    return s.filter(x -> (Object) x != null);
  }

  Stream<Object> parenthesizedBody(Stream<@Nullable Object> s) {
    return s.filter(x -> (x != null));
  }

  Stream<Object> conditional(Stream<@Nullable Object> s, boolean c, Object y) {
    // :: error: return.type.incompatible
    return s.filter(x -> (c ? x : y) != null);
  }

  Stream<Object> assignment(Stream<@Nullable Object> s, Object y) {
    // :: error: return.type.incompatible
    return s.filter(x -> (x = y) != null);
  }

  Stream<Object> literal(Stream<@Nullable Object> s) {
    // :: error: return.type.incompatible
    return s.filter(x -> "" != null);
  }
}
