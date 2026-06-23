import org.springframework.stereotype.Component;

@Component
public class JwtFilter extends OncePerRequestFilter{

    
    private JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil){
        this.jwtUtil = jwtUtil;
    }

    @Autowired
    private CustomUserDetailsService userDetailsService;


    @Override
    public void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain
                    )throws ServletException, IOException{

        String authHeader = request.getHeader("Authorization");

        if(authHeader!=null && authHeader.startsWith("Bearer ")){

            String token = authHeader.subString(7);
            String username = jwtUtil.extractUsername(token);
            
            if(username!=null && SecurityContextHolder.getContext.getAuthentication()==null){

                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if(jwtUtil.validateToken(token,userDetails)){
                    UsernamePasswordAuthenticationToken auth = 
                            new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                            );
                    SecurityContextHolder
                            .getContext()
                            .setAuthentication(auth)
                }

            }
        }

        filterChain.doFilter(request,response);
    }

}
