#import <UIKit/UIKit.h>

void BWInspectorDragBegin(UIView *view, NSSet<UITouch *> *touches, BOOL eligible);
void BWInspectorDragMove(UIView *view, NSSet<UITouch *> *touches);
void BWInspectorDragEnd(UIView *view, NSSet<UITouch *> *touches);
void BWInspectorDragCancel(UIView *view);
