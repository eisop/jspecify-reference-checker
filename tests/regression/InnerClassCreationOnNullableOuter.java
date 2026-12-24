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

// Test case that the enclosing instance of an inner class creation must not be null.

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
class InnerClassCreationOnNullableOuter {
  class Inner {}

  Inner nullable(@Nullable InnerClassCreationOnNullableOuter outer) {
    // :: error: (dereference)
    return outer.new Inner();
  }

  Inner nullableAnonymous(@Nullable InnerClassCreationOnNullableOuter outer) {
    // :: error: (dereference)
    return outer.new Inner() {};
  }

  Inner nullChecked(@Nullable InnerClassCreationOnNullableOuter outer) {
    if (outer != null) {
      return outer.new Inner();
    }
    return new Inner();
  }

  Inner nonNull(InnerClassCreationOnNullableOuter outer) {
    return outer.new Inner();
  }

  Inner explicitThis() {
    return this.new Inner();
  }
}
