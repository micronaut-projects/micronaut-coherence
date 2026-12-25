/*
 * Copyright 2017-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package example;

import com.tangosol.net.NamedMap;
import com.tangosol.net.Session;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.Put;
import io.micronaut.runtime.Micronaut;
import io.micronaut.scheduling.TaskExecutors;
import io.micronaut.scheduling.annotation.ExecuteOn;

@Controller("/orders")
@ExecuteOn(TaskExecutors.BLOCKING)
public class Application {
    private final NamedMap<Integer, String> orders;

    public Application(Session session) {
        orders = session.getMap("orders");
    }

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }

    @Put(uri = "/{id}/{value}", produces = MediaType.TEXT_PLAIN)
    public String put(int id, String value) {
        orders.put(id, value);
        return value;
    }

    @Get(uri = "/{id}", produces = MediaType.TEXT_PLAIN)
    public String get(int id) {
        return orders.get(id);
    }
}
