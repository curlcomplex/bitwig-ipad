#import <UIKit/UIKit.h>
#include <stdatomic.h>
#include <time.h>

static __weak UIView *dragView;
static __weak UITouch *dragTouch;
static UILabel *dragValue;
static CGPoint fingerPoint;
static _Atomic(uint64_t) contactStart;

static void placeDragValue(void) {
    UIWindow *window = dragView.window;
    CGRect area = CGRectInset(UIEdgeInsetsInsetRect(window.bounds, window.safeAreaInsets), 8, 8);
    CGSize text = [dragValue sizeThatFits:area.size];
    CGFloat width = MIN(CGRectGetWidth(area), MAX(54, ceil(text.width) + 22));
    CGFloat height = 32;
    CGFloat x = MAX(CGRectGetMinX(area), MIN(fingerPoint.x - width / 2, CGRectGetMaxX(area) - width));
    CGFloat y = fingerPoint.y - height - 23;
    if (y < CGRectGetMinY(area)) y = fingerPoint.y + 23;
    y = MAX(CGRectGetMinY(area), MIN(y, CGRectGetMaxY(area) - height));
    dragValue.frame = CGRectIntegral(CGRectMake(x, y, width, height));
}

void BWInspectorDragCancel(UIView *view) {
    if (dragView != view) return;
    atomic_store(&contactStart, 0);
    [dragValue removeFromSuperview];
    dragValue = nil;
    dragView = nil;
    dragTouch = nil;
}

void BWInspectorDragBegin(UIView *view, NSSet<UITouch *> *touches, BOOL eligible) {
    if (dragView) {
        BWInspectorDragCancel(dragView);
        return;
    }
    UITouch *touch = touches.anyObject;
    if (!eligible || touches.count != 1 || touch.type != UITouchTypeDirect) return;
    dragView = view;
    dragTouch = touch;
    fingerPoint = [touch locationInView:view.window];
    // Bitwig stamps Java drag events with System.nanoTime(), which the local
    // Darwin JVM derives from mach_absolute_time (the uptime clock).
    atomic_store(&contactStart, clock_gettime_nsec_np(CLOCK_UPTIME_RAW));
}

void BWInspectorDragMove(UIView *view, NSSet<UITouch *> *touches) {
    UITouch *touch = dragTouch;
    if (dragView != view || !touch || ![touches containsObject:touch]) return;
    fingerPoint = [touch locationInView:view.window];
    if (dragValue) placeDragValue();
}

void BWInspectorDragEnd(UIView *view, NSSet<UITouch *> *touches) {
    UITouch *touch = dragTouch;
    if (touch && [touches containsObject:touch]) BWInspectorDragCancel(view);
}

void BWUIKitShowInspectorDragValue(NSString *value, uint64_t eventTime) {
    const uint64_t start = atomic_load(&contactStart);
    if (!start) return;
    if (eventTime < start) {
        if ([NSProcessInfo.processInfo.arguments containsObject:@"--native-touch-trace"]) {
            fprintf(stdout, "[UIKit Inspector drag] stale event=%llu contact=%llu\n",
                    (unsigned long long)eventTime, (unsigned long long)start);
            fflush(stdout);
        }
        return;
    }
    dispatch_block_t update = ^{
        UIWindow *window = dragView.window;
        if (!window || window.hidden || atomic_load(&contactStart) != start) return;
        if (!dragValue) {
            dragValue = [[UILabel alloc] init];
            dragValue.userInteractionEnabled = NO;
            dragValue.accessibilityElementsHidden = YES;
            dragValue.textAlignment = NSTextAlignmentCenter;
            dragValue.font = [UIFont monospacedDigitSystemFontOfSize:17 weight:UIFontWeightSemibold];
            dragValue.textColor = UIColor.whiteColor;
            dragValue.backgroundColor = [UIColor colorWithWhite:0.12 alpha:0.96];
            dragValue.layer.cornerRadius = 8;
            dragValue.clipsToBounds = YES;
            [window addSubview:dragValue];
        }
        if ([NSProcessInfo.processInfo.arguments containsObject:@"--native-touch-trace"] &&
            ![dragValue.text isEqualToString:value]) {
            fprintf(stdout, "[UIKit Inspector drag] value=%s\n", value.UTF8String);
            fflush(stdout);
        }
        dragValue.text = value;
        placeDragValue();
    };
    if (NSThread.isMainThread) update();
    else dispatch_async(dispatch_get_main_queue(), update);
}
