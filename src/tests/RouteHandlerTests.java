package tests;

import controller.RouteHandler;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import java.util.Arrays;

public class RouteHandlerTests {

    RouteHandler routeHandler = new RouteHandler();

    @Test
    public void testGetRouteNull() {
        RouteHandler.Route expected = new RouteHandler.Route("/", new String[] {});
        RouteHandler.Route response = routeHandler.getRoute("");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRouteNoArguments() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/", new String[] {});
        RouteHandler.Route response = routeHandler.getRoute("/page/");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRouteOneArgument() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/", new String[] {"id=0"});
        RouteHandler.Route response = routeHandler.getRoute("/page/?id=0");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRouteManyArguments() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/", new String[] {"id=0", "name=1"});
        RouteHandler.Route response = routeHandler.getRoute("/page/?id=0&name=1");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRoutePageSlashAdding() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/", new String[] {});
        RouteHandler.Route response = routeHandler.getRoute("/page");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRouteMalformedArgumentsNoQuestion() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/id=0/", new String[] {});
        RouteHandler.Route response = routeHandler.getRoute("/page/id=0");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }

    @Test
    public void testGetRouteMalformedArgumentMultipleQuestion() {
        RouteHandler.Route expected = new RouteHandler.Route("/page/", new String[] {"", "id=0"});
        RouteHandler.Route response = routeHandler.getRoute("/page/??id=0");
        Assertions.assertEquals(expected.page(), response.page());
        Assertions.assertArrayEquals(expected.arguments(), response.arguments());
    }
}
