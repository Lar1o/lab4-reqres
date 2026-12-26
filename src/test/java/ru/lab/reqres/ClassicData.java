package ru.lab.reqres;

import ru.lab.reqres.model.ItemResponse;
import ru.lab.reqres.model.PageResponse;
import ru.lab.reqres.model.ResourceData;
import ru.lab.reqres.model.UserData;

import java.util.List;

final class ClassicData {
    static final ItemResponse<UserData> JANET = new ItemResponse<>(
            user(2, "janet.weaver", "Janet", "Weaver"));

    static final PageResponse<UserData> USERS_PAGE_TWO = new PageResponse<>(2, 6, 12, 2, List.of(
            user(7, "michael.lawson", "Michael", "Lawson"),
            user(8, "lindsay.ferguson", "Lindsay", "Ferguson"),
            user(9, "tobias.funke", "Tobias", "Funke"),
            user(10, "byron.fields", "Byron", "Fields"),
            user(11, "george.edwards", "George", "Edwards"),
            user(12, "rachel.howell", "Rachel", "Howell")
    ));

    private static final ResourceData FUCHSIA_ROSE =
            new ResourceData(2, "fuchsia rose", 2001, "#C74375", "17-2031");
    static final ItemResponse<ResourceData> RESOURCE_TWO = new ItemResponse<>(FUCHSIA_ROSE);

    static final PageResponse<ResourceData> RESOURCES_PAGE_ONE = new PageResponse<>(1, 6, 12, 2, List.of(
            new ResourceData(1, "cerulean", 2000, "#98B2D1", "15-4020"),
            FUCHSIA_ROSE,
            new ResourceData(3, "true red", 2002, "#BF1932", "19-1664"),
            new ResourceData(4, "aqua sky", 2003, "#7BC4C4", "14-4811"),
            new ResourceData(5, "tigerlily", 2004, "#E2583E", "17-1456"),
            new ResourceData(6, "blue turquoise", 2005, "#53B0AE", "15-5217")
    ));

    private ClassicData() {}

    private static UserData user(int id, String emailName, String firstName, String lastName) {
        return new UserData(id, emailName + "@reqres.in", firstName, lastName,
                "https://reqres.in/img/faces/" + id + "-image.jpg");
    }
}
