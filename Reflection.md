Reflection on Entry #5:

When I first planned the game, I wanted the user to restart from the original position every down. So after a tackle, the runningback would start from the original posiiton again. However, i decided against this when I realized how hard it actually was to get to the endzone. So when it came time to have ZOO ai to creae the four-down and tackling system, I had it keep track of where the runningback got tackled and to start the next down from there. I specfcially gave it this prompt: "After a tackle, use the tackle location as the new line of scrimmage. Spawn offensive linemen there and the running back a short distance behind them. Reposition defenders accordingly, avoiding overlaps, endzone, and out-of-bounds spawns."

What Zoo did was shift the entire formation together by the same horizantal distance. The reason it did this in it's own words are " The whole formation is translated rigidly by a single dx. Because every sprite moves by the same amount, the hand-tuned gaps are preserved, so no new overlaps are introduced at the restart." So basically, it was to keep the spacing between the players and prevent overlap. However, as the runningback gained yardage and made his way down the field, the defenders would be positioned out of bounds, which isn't allowed so the yardage gained would be nullified because the program wouldn't allow the defenders to be placed out of bounds. This is a spec gap because I did not intially specficy that the positioning of the defenders should be independednt of the posotioning of the offensive line.

To fix this bug I gave a new prompt but this time I was more specific. The prompt I used is: " Fix the line-of-scrimmage positioning after tackles. Position and clamp the offensive and defensive formations independently so that defenders reaching the field boundary do not cause the offense to lose previously gained yardage. Prevent overlaps and out-of-bounds spawns while preserving existing gameplay." Zoo then redid this part and this is an excerpt from one of Zoo's repsonses: "Defenders shift by the same dx to keep their relative spacing, then are clamped to the field independently. They now compress toward the end zone instead of pulling the offense back." So after my new prompt, the offensive lineman could now move up without the defenders impeding. The defenders could start in the field without erasing yards gained by the user, and after I played multiple downs, the game was easier and smoother. The specfic code is this: in GamePanel.java this is a part of the code from the startNextDown() method:
"double dx = targetLos - lineOrigin;
for (Sprite s : sprites) {
if (s instanceof Player) {
((Player) s).shiftOrigin(dx);
} else if (s instanceof Blocker) {
((Blocker) s).shiftOrigin(dx);
}
}"
This code in conjunction with this loop also in the same method
"for (Sprite s : sprites) {
if (s instanceof Defender) {
Defender d = (Defender) s;
d.shiftOrigin(dx);
double hi = fieldW - margin - d.getWidth();
double cur = d.getStartX();
double clamped = Math.max(margin, Math.min(cur, hi));
if (clamped != cur) {
d.shiftOrigin(clamped - cur);
}
}
}

resetPositions();"
is the backbone of the logic behind the downs and yardage gaining system.

Next time, I would focus on giving more detailed prompts to the AI, with clear logic and rules so it doesn't have to come up with too much on it's own and my thought can transfer clearly. I also think I will continue keeping an eye on what the AI is generating and the logic it has behind the code.
