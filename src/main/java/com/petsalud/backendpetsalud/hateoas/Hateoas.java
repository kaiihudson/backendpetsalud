package com.petsalud.backendpetsalud.hateoas;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;

import java.util.List;
import java.util.function.Function;

public final class Hateoas {

    private Hateoas() {
    }

    public static <T> EntityModel<T> model(T content, Link... links) {
        return EntityModel.of(content, links);
    }

    public static <T> CollectionModel<EntityModel<T>> collection(List<T> content, Link selfLink, Function<T, Link[]> linkMapper) {
        List<EntityModel<T>> models = content.stream()
                .map(item -> EntityModel.of(item, linkMapper.apply(item)))
                .toList();
        return CollectionModel.of(models, selfLink);
    }
}
