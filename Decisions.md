Name: Venkata Vudayagiri
My Twist: I am gonna make a leaderboard which ranks how fast the user was able to get a touchdown in each level of the game. This twist is the right size because after successfully completing each level, it shows the rankings of who completed the level the fastest. There is a seperate leaderboard for the regular season, the playoffs, and the superbowl--which are the three levels of difficulty users progress through. The leaderboard aspect also encourages users to retry each level and to keep playing to beat their own score. My twist's tests will check that it stores the ten best times for that specific level and that the records stay even after exisitng the game.
Decomposition:
| # | Step | Oracle |
|---|------|--------|
| 1 | Grid + player rendering | Eyes |
| 2 | Keyboard Movements | Eyes + run |
| 3 | Boundaries(out of bounds) | Test + Run |
| 4 | Add Endzone + touchdown | Test + Run |
| 5 | Mud Patches | Eyes + run + Test |
| 6 | Defensive Lineman(type of Opponent) + movement(limited to line of scrimmage) | Eyes + run|
| 7 | Collision Detection| Test + Run |
| 8 | Four-Down System + reset position after tackle| Test + run |
| 9 | Non-Lineman + movement(chasing player) | Eyes + Run |
| 10 | Teammates Blockers + movement | Eyes + run + Test |
| 11 | Create Next Level of Difficulty(Playoffs; More mud,players, and players opponents are faster) | Eyes + run |
| 12| Create Final Level (Superbowl;More mud,players, and players opponents are faster) | Eyes + Run |
| 13 | Winning | Eyes + test + run |
| 14 | Losing | Eyes + run + Test |
| 15 | Reset | Test + Run + eyes |
| 16 | Level-Skip Key | Eyes + Run + test |
| 17 | Timer + Downs Display | Eyes + Test |
| 18 | Start + Title Screen + instructions | Eyes |
| 19 | Record and rank completion times separately for each level | Eyes + Run + test |
| 20 | Save and load leaderboard records | Eyes + run + Test |
| 21 | Display the leaderboards | Eyes |
| 22 | Different Team Uniforms for each Level| Eyes |
| 23 | Add player and defender animations + different Artwork | Eyes + run |

Grader Tour:

| Requirement                        | Where to See it                                                                                                                                                                                                                                        |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Two kinds of Opponents             | Defensive lineman patrol near the line of scrimmage, while non-defensive lineman actively chase the runningback. Both are in all three levels                                                                                                          |
| Three kinds of things in the world | Offensive Lineman block the defenders, mud patches slow players down, and the end zone allows the players to score a toucdown.                                                                                                                         |
| Three Stages                       | Regular Season game against the Dallas Cowboys. Playoff Game against the San Fransisco 49ers. Superbowl game against the KC Chiefs. Each level increases in difficulty. To skip through to all three levels, you can click N                           |
| Animation                          | The runningback(the user) which is #44 and defenders have running animations while they are moving. This involves the moevement of ther arms and legs.                                                                                                 |
| Twist                              | Each level has a persistent leaderboard that displays the ten fastest touchdown times along with the player names. The leaderboard is a assecible from the title screen and appear after completing each level. Records remain after closing the game. |

Artwork Sources: All player sprites, team uniforms, animations, mud patches, football field graphics, and screen graphics were created programmatically using Java Graphics2D with the assistance of Zoo AI.

### Entry 1 - Football Field Rendering

Prompt: add vertical stripped lines to the background.
Result: Accepted. It added lines to the already green background to make it look like the yardlines of a football field.
Verified by: I ran the program and checked visually that the background looked like a football field and it didn't js have random white lines.
Went wrong: Nothing.

## Entry 2 - Keyboard Movement

Prompt: Add keyboard controls to the players so that up, down, left, and right arrow keys move the player in that direction. The player should move in that direction when the key is pressed and then stop when it is released.
Result: Accepted. It made the keyboard controls very well.
Verified by: I ran the game, and checked out the controls. They worked very well.
Went wrong: Nothing.

## Entry 3 - End Zone + Touchdown Detection

Prompt: I asked ZOO ai to implement touchdown detection. It should be a touchdown when the player eneters the endzone and it should display a "TOUCHDOWN!" message, and it should stop the player's movement.
Result: Accepted. It implemented touchdown detection and added a message indicating the player had scored.
Verified by: I ran the game and moved the player to the endzone to check whether the touchdown was detected.
Went Wrong: Spec gap. When the player came to the endzone line, they would stop. It would register as a touchdown, but it felt unnatural. I addressed this by telling Zoo AI the issue and aasking it to fix it.

## Entry 4 - Defender Difficulty

Prompt: Reduce the speed of non-lineman by 20% and delay their pursuit by one second at the start of each down.

Result: Accepted. Zoo reduced the speed of the chasing defenders and added a little bit of a delay right after the user starts moving for the chasers to start moving.

Verified by: I tested the game by playing it. I tried beating it, and it was still hard but much more possible to be done.

Went Wrong: Spec gap. When I first put the defenders in the game, I didn't account for how hard they would be. This is why I had to adjust their speed and give them a bit of a delay.

## Entry 5 - Line of Scrimmage - REJECTED DIFF

Prompt: After a tackle, use the tackle location as the new line of scrimmage. Spawn offensive linemen there and the running back a short distance behind them. Reposition defenders accordingly, avoiding overlaps, endzone, and out-of-bounds spawns.

Result: Rejected. Because the AI shifted the entire formation using a single horizontal displacement, when defenders reached the field boundary, they restricted the movement of the offensive line, causing the running back to lose previously gained yardage. The new implementation repositioned and clamped the offensive and defensive units independently. I accepted the new diff.

Verified by: I reviewed the diff and identified that the defenders' positions could interfere with the placement of the offensive line. After the revised Diff, the AI compiled the program successfully. I tested multiple downs, and the tackles and downs system worked way smoother and made more sense. It ultimately made the game feel more polished and like football.

Went Wrong: Spec gap. I did not initially specify that the defenders' positions should not affect the placement of the offensive line. I refined my specification to separate offensive and defensive positioning while preserving earned yardage and preventing out-of-bounds spawns.

## Entry 6 - Persistent Leaderboard - TWIST

Prompt: For this one, to avoid giving Zoo too big of a task, I used three different prompts to break down the work. First: Record and rank the top 10 fastest touchdown times with player names separately for each level. Exclude skipped and failed levels. Second: Save and load leaderboard records using local text files so records persist after restarting the game. Third: Add a leaderboard screen accessible from the title screen and after touchdowns, displaying rankings, names, and completion times for all three levels.

Result: ACCEPETED. At the end of the three parts, the cumulative result was a very well functioning leaderboard. It displays each of the times for each level seprately and pops up between each level.

Verified by: I initially did a bunch of runs to make sure it works and it did. I have also been checking through the rest of the times I play the game that the leaderboard works as intended. I also asked Zoo to write tests for the leaderboard.

Went Wrong: Nothing.
